// FILE: src/main/java/org/money/money/listeners/InteractRouterListener.java
package org.money.money.listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.money.money.Main;
import org.money.money.gui.ServerSelectionGUI;
import org.money.money.session.HubService;
import org.money.money.session.SessionService;

/**
 * Canonical interact-event router for hotbar actions across lobby/waiting/spectator flows.
 */
public class InteractRouterListener implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        ItemStack it = e.getItem();
        if (it == null) return;

        InteractionRoutingRules.ItemKey itemKey = switch (it.getType()) {
            case COMPASS -> InteractionRoutingRules.ItemKey.COMPASS;
            case RED_CONCRETE, RED_DYE -> InteractionRoutingRules.ItemKey.HUB_ITEM;
            default -> InteractionRoutingRules.ItemKey.OTHER;
        };

        InteractionRoutingRules.Action action =
                InteractionRoutingRules.resolveAction(SessionService.get().getState(p), itemKey);

        if (action == InteractionRoutingRules.Action.OPEN_SERVER_MENU) {
            e.setCancelled(true);
            ServerSelectionGUI.open(p, Main.getInstance().getMapRegistry().getMaps());
            return;
        }

        if (action == InteractionRoutingRules.Action.RETURN_TO_LOBBY) {
            e.setCancelled(true);
            HubService.sendToHub(p);
        }
    }
}
