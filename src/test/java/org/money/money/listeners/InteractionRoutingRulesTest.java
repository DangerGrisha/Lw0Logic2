package org.money.money.listeners;

import org.junit.jupiter.api.Test;
import org.money.money.session.PlayerState;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InteractionRoutingRulesTest {

    @Test
    void resolvesCompassToServerMenuForLobby() {
        assertEquals(
                InteractionRoutingRules.Action.OPEN_SERVER_MENU,
                InteractionRoutingRules.resolveAction(PlayerState.LOBBY, InteractionRoutingRules.ItemKey.COMPASS)
        );
    }

    @Test
    void resolvesRedConcreteToLobbyForWaiting() {
        assertEquals(
                InteractionRoutingRules.Action.RETURN_TO_LOBBY,
                InteractionRoutingRules.resolveAction(PlayerState.WAITING, InteractionRoutingRules.ItemKey.RED_CONCRETE)
        );
    }

    @Test
    void ignoresUnmappedItem() {
        assertEquals(
                InteractionRoutingRules.Action.NONE,
                InteractionRoutingRules.resolveAction(PlayerState.WAITING, InteractionRoutingRules.ItemKey.OTHER)
        );
    }
}
