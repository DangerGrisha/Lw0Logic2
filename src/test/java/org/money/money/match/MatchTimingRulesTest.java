package org.money.money.match;

import org.junit.jupiter.api.Test;
import org.money.money.config.MapDefinition;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchTimingRulesTest {

    @Test
    void resolveMatchSecondsUsesDefaultWhenMapIsMissing() {
        assertEquals(1200, MatchTimingRules.resolveMatchSeconds(null));
    }

    @Test
    void resolveMatchSecondsUsesMapBorderTotalWhenValid() {
        MapDefinition map = testMapWithBorderTotal(900);
        assertEquals(900, MatchTimingRules.resolveMatchSeconds(map));
    }

    @Test
    void resolveMatchSecondsClampsNonPositiveBorderTotal() {
        MapDefinition map = testMapWithBorderTotal(0);
        assertEquals(1, MatchTimingRules.resolveMatchSeconds(map));
    }

    private static MapDefinition testMapWithBorderTotal(int totalSeconds) {
        return new MapDefinition(
                "id",
                "display",
                "world",
                "template",
                2,
                10,
                true,
                new MapDefinition.BorderSettings(
                        0.5, 0.5,
                        200.0, 1.0,
                        totalSeconds, 600, 540,
                        2.0, 0.0, 10, 5
                ),
                new MapDefinition.SpawnSettings(0.5, 70.0, 0.5, 25.0),
                new MapDefinition.MobSettings(false, 10, 2, 4, 16, 6.0, 3.0)
        );
    }
}
