package org.money.money.listeners;

import org.money.money.session.PlayerState;

public final class InteractionRoutingRules {

    public enum ItemKey {
        COMPASS,
        RED_CONCRETE,
        OTHER
    }

    public enum Action {
        NONE,
        OPEN_SERVER_MENU,
        RETURN_TO_LOBBY
    }

    private InteractionRoutingRules() {}

    /**
     * Resolves primary hotbar item action for a player state and clicked material.
     */
    public static Action resolveAction(PlayerState state, ItemKey itemType) {
        if (state == null || itemType == null) return Action.NONE;

        if (itemType == ItemKey.COMPASS && (state == PlayerState.LOBBY || state == PlayerState.WAITING || state == PlayerState.SPECTATOR)) {
            return Action.OPEN_SERVER_MENU;
        }

        if (itemType == ItemKey.RED_CONCRETE && (state == PlayerState.WAITING || state == PlayerState.SPECTATOR)) {
            return Action.RETURN_TO_LOBBY;
        }

        return Action.NONE;
    }
}
