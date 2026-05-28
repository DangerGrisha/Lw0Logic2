package org.money.money.match;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;
import org.money.money.Main;
import org.money.money.config.MapDefinition;
import org.money.money.gui.GuiRefreshService;
import org.money.money.world.MatchWorld;
import org.money.money.world.MatchWorldService;
import org.money.money.world.WorldState;

public final class WorldService {

    private WorldService() {}

    // lowercase the key to avoid case bugs
    private static final java.util.Set<String> restarting = new java.util.HashSet<>();

    public static boolean isRestarting(String worldName) {
        return restarting.contains(worldName.toLowerCase());
    }

    public static void markRestarting(String worldName) {
        restarting.add(worldName.toLowerCase());
        OpsLog.info("world_reset", worldName, null, null, "mark restarting");
    }

    public static void unmarkRestarting(String worldName) {
        restarting.remove(worldName.toLowerCase());
        OpsLog.info("world_reset", worldName, null, null, "unmark restarting");
    }

    private static void cmd(String s) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s);
        OpsLog.info("world_reset_cmd", null, null, null, s);
    }

    /**
     * Resets a match world by deleting/recloning via Multiverse commands.
     * When reset fails, restarting flag is cleared to avoid stuck-world state.
     */
    public static void resetWorld(String worldName) {
        if (worldName == null || worldName.isBlank()) {
            OpsLog.warn("world_reset", worldName, null, "invalid_world_name", "resetWorld called with invalid world name");
            return;
        }

        markRestarting(worldName);

        new BukkitRunnable() {
            @Override public void run() {
                MapDefinition map = Main.getInstance().getMapRegistry().byWorld(worldName);
                if (map == null) {
                    failReset(worldName, "map config not found for world");
                    return;
                }

                String templateWorld = WorldResetRules.resolveTemplateWorld(map);
                if (templateWorld == null) {
                    failReset(worldName, "templateWorld missing/blank for map id=" + map.id);
                    return;
                }

                try {
                    // 0) unload if currently loaded
                    World w = Bukkit.getWorld(worldName);
                    if (w != null) {
                        boolean ok = Bukkit.unloadWorld(w, false);
                        OpsLog.info("world_reset", worldName, null, null, "unload result=" + ok);
                    }

                    // 1) ensure MV knows the world before delete
                    cmd("mv import " + worldName + " normal");

                    // 2) delete + confirm
                    cmd("mv delete " + worldName);
                    cmd("mv confirm");

                    // 3) cleanup registration
                    cmd("mv remove " + worldName);

                    // 4) clone from template
                    cmd("mv clone " + templateWorld + " " + worldName);

                    // 4.5) drop the cloned identity files so the clone gets a FRESH unique UID.
                    //      Otherwise it inherits the template's uid.dat and Bukkit refuses to load it
                    //      ("duplicate of another world / Error trying to load world").
                    clearWorldIdentity(worldName);

                    // 5) import + load
                    cmd("mv import " + worldName + " normal");
                    cmd("mv load " + worldName);
                } catch (Exception e) {
                    failReset(worldName, "exception while resetting: " + e.getMessage());
                    return;
                }

                // 6) verify load and clear restart state safely
                new BukkitRunnable() {
                    @Override public void run() {
                        boolean loaded = Bukkit.getWorld(worldName) != null;
                        OpsLog.info("world_reset", worldName, null, null, "post-load loaded=" + loaded);

                        if (loaded) {
                            unmarkRestarting(worldName);

                            MatchWorld mw = MatchWorldService.getOrCreate(worldName);
                            mw.setState(WorldState.AVAILABLE);
                            mw.setCountdownTask(null);

                            GuiRefreshService.refreshServerSelectionForAllViewers();
                        } else {
                            failReset(worldName, "world not loaded after reset sequence");
                        }
                    }
                }.runTaskLater(Main.getInstance(), 40L);
            }
        }.runTask(Main.getInstance());


    }

    /**
     * Deletes a freshly cloned world's identity files (uid.dat, session.lock) so Bukkit assigns a
     * new unique UID on load instead of treating it as a duplicate of the template world.
     */
    private static void clearWorldIdentity(String worldName) {
        try {
            java.io.File dir = new java.io.File(Bukkit.getWorldContainer(), worldName);
            java.io.File uid = new java.io.File(dir, "uid.dat");
            java.io.File lock = new java.io.File(dir, "session.lock");
            if (uid.exists()) {
                OpsLog.info("world_reset", worldName, null, null, "delete uid.dat ok=" + uid.delete());
            }
            if (lock.exists()) lock.delete();
        } catch (Exception e) {
            OpsLog.warn("world_reset", worldName, null, "uid_cleanup_failed", String.valueOf(e.getMessage()));
        }
    }

    private static void failReset(String worldName, String reason) {
        OpsLog.warn("world_reset", worldName, null, reason, "reset failed");
        unmarkRestarting(worldName);

        MatchWorld mw = MatchWorldService.getOrCreate(worldName);
        mw.setState(WorldState.AVAILABLE);
        mw.setCountdownTask(null);

        GuiRefreshService.refreshServerSelectionForAllViewers();
    }
}
