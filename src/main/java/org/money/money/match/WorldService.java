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
        Main.getInstance().getLogger().info("[WorldService] markRestarting " + worldName);
    }

    public static void unmarkRestarting(String worldName) {
        restarting.remove(worldName.toLowerCase());
        Main.getInstance().getLogger().info("[WorldService] unmarkRestarting " + worldName);
    }

    private static void cmd(String s) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s);
        Main.getInstance().getLogger().info("[WorldService] cmd> " + s);
    }

    /**
     * Resets a match world by deleting/recloning via Multiverse commands.
     * When reset fails, restarting flag is cleared to avoid stuck-world state.
     */
    public static void resetWorld(String worldName) {
        if (worldName == null || worldName.isBlank()) {
            Main.getInstance().getLogger().warning("[WorldService] resetWorld called with invalid worldName");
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
                        Main.getInstance().getLogger().info("[WorldService] unload Bukkit " + worldName + " -> " + ok);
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
                        Main.getInstance().getLogger().info("[WorldService] post-load check " + worldName + " loaded=" + loaded);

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

    private static void failReset(String worldName, String reason) {
        Main.getInstance().getLogger().warning("[WorldService] reset failed world=" + worldName + " reason=" + reason);
        unmarkRestarting(worldName);

        MatchWorld mw = MatchWorldService.getOrCreate(worldName);
        mw.setState(WorldState.AVAILABLE);
        mw.setCountdownTask(null);

        GuiRefreshService.refreshServerSelectionForAllViewers();
    }
}
