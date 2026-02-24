package org.money.money.match;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QueueRulesTest {

    @Test
    void normalizeMinPlayersReturnsConfiguredValueWhenValid() {
        assertEquals(4, QueueRules.normalizeMinPlayers(4));
    }

    @Test
    void normalizeMinPlayersClampsZeroToOne() {
        assertEquals(1, QueueRules.normalizeMinPlayers(0));
    }

    @Test
    void normalizeMinPlayersClampsNegativeToOne() {
        assertEquals(1, QueueRules.normalizeMinPlayers(-5));
    }
}
