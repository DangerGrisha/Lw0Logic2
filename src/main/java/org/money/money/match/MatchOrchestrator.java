package org.money.money.match;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.money.money.Main;
import org.money.money.config.MapDefinition;
import org.money.money.match.WorldService;
import org.money.money.session.ClassItemManager;
import org.money.money.session.HubService;
import org.money.money.session.PlayerState;
import org.money.money.session.SessionService;
import org.money.money.world.MatchWorld;
import org.money.money.world.MatchWorldService;
import org.money.money.world.WorldState;

import static org.money.money.items.InventoryUtil.wipeInventoryAll;
import static org.money.money.match.MobSpawnService.spawnPassiveMobsForMap;

public final class MatchOrchestrator {

    private MatchOrchestrator() {}

    public static void onCountdownFinished(String worldName) {
        ClassSelectionService.start(worldName);
    }

    public static void afterClassSelection(String worldName) {
        startMatch(worldName);
    }

    /**
     * Transitions a world to running state and starts match systems (teams, mobs, border, timer).
     */
    public static void startMatch(String worldName) {
        World w = Bukkit.getWorld(worldName);
        if (w == null) {
            OpsLog.warn("match_start", worldName, null, "world_not_loaded", "cannot start match");
            return;
        }

        MatchWorld mw = MatchWorldService.getOrCreate(worldName);
        mw.setState(WorldState.RUNNING);

        // move players to IN_GAME + record them as match participants (for win/loss stats)
        for (Player p : w.getPlayers()) {
            SessionService.get().setState(p, PlayerState.IN_GAME);
            org.money.money.stats.StatsService.get().addParticipant(worldName, p.getUniqueId());
        }

        // ✅ teleport + freeze 5 seconds
        SpawnService.teleportTeamsTogether(worldName);
        wipeInventoryAll(worldName);                     // очистка (если надо)
        Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
            for (Player p : Bukkit.getWorld(worldName).getPlayers()) {
                ClassItemManager.giveItemsForTaggedClass(p);
            }
        }, 1L);

        //give colors of teams in scoreboard and on nicknames
        TeamService.applyColorTeamsToScoreboard(w);

        // ✅ kits hook (temporary)
        for (Player p : w.getPlayers()) {
            String c = ClassSelectionService.getChosen(p.getUniqueId()).orElse("UNKNOWN");
            p.sendMessage("§a[KIT] class=" + c + " (hook later)");
        }

        //give totems
        ItemStack totems = new ItemStack(Material.TOTEM_OF_UNDYING, 5);

        for (Player p : w.getPlayers()) {
            var leftover = p.getInventory().addItem(totems.clone());
            if (!leftover.isEmpty()) {
                // inventory full -> drop leftovers at player
                leftover.values().forEach(it -> w.dropItemNaturally(p.getLocation(), it));
            }
            p.updateInventory();
        }

        //spawn mobs
        spawnPassiveMobsForMap(worldName);

        // border + match timer are both map-driven
        MapDefinition map = Main.getInstance().getMapRegistry().byWorld(worldName);
        BorderService.applyOnMatchStart(worldName, map);

        MatchTimer.start(worldName, MatchTimingRules.resolveMatchSeconds(map));


        OpsLog.info("match_start", worldName, null, null, "match systems started");
        Bukkit.broadcastMessage("§a[Match] Started in " + worldName);
    }

    public static void endMatch(String worldName) {
        endMatch(worldName, false);
    }

    /**
     * Ends current match and starts world reset flow.
     * @param force when true, bypasses "already restarting" guard (used by /endgame).
     */
    public static void endMatch(String worldName, boolean force) {
        MatchWorld mw = MatchWorldService.getOrCreate(worldName);

        if (MatchEndRules.shouldSkipEnd(mw.getState(), force)) {
            OpsLog.info("match_end", worldName, null, "already_restarting", "skipping duplicate end flow");
            return;
        }

        mw.setState(WorldState.RESTARTING);
        OpsLog.info("match_end", worldName, null, force ? "forced" : null, "begin end flow");

        // stop timer + stop queue countdown if running
        MatchTimer.stop(worldName);
        QueueService.stopCountdown(worldName);

        World w = Bukkit.getWorld(worldName);
        if (w != null) {
            for (Player p : w.getPlayers()) {
                // send back to fixed hub location + apply lobby rules
                HubService.sendToHub(p);
                ClassSelectionService.clearPlayer(p.getUniqueId());
            }
        }
        //remove boarder to default
        BorderService.resetToDefault(worldName);
        MatchTimer.stop(worldName);

        Bukkit.broadcastMessage("§e[Match] Ended in " + worldName + ". Restarting world...");

        // refresh stat leaderboards now that the match result is recorded
        org.money.money.stats.StatHologramService.refresh();

        // reset world to template
        WorldService.resetWorld(worldName);
    }
}
