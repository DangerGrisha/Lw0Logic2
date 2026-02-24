package org.money.money.session;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.money.money.match.OpsLog;

public final class HubService {

    private HubService() {}

    /**
     * Sends a player to fixed hub lobby location and applies LOBBY state rules.
     */
    public static void sendToHub(Player player) {
        SessionService.get().setState(player, PlayerState.LOBBY);

        World world = Bukkit.getWorld(HubCoordinates.WORLD);
        if (world == null) {
            OpsLog.warn("hub_tp", null, player.getName(), "hub_world_not_found", "world=" + HubCoordinates.WORLD);
            return;
        }

        Location target = new Location(world, HubCoordinates.X, HubCoordinates.Y, HubCoordinates.Z, HubCoordinates.YAW, HubCoordinates.PITCH);
        player.teleport(target);
        OpsLog.info("hub_tp", HubCoordinates.WORLD, player.getName(), null, "teleported to fixed hub location");
    }
}
