package org.money.money.match;

import org.junit.jupiter.api.Test;
import org.money.money.world.WorldState;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchEndRulesTest {

    @Test
    void skipsWhenRestartingAndNotForced() {
        assertTrue(MatchEndRules.shouldSkipEnd(WorldState.RESTARTING, false));
    }

    @Test
    void doesNotSkipWhenRestartingButForced() {
        assertFalse(MatchEndRules.shouldSkipEnd(WorldState.RESTARTING, true));
    }

    @Test
    void doesNotSkipWhenNotRestarting() {
        assertFalse(MatchEndRules.shouldSkipEnd(WorldState.RUNNING, false));
    }
}
