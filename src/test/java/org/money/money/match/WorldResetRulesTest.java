package org.money.money.match;

import org.junit.jupiter.api.Test;
import org.money.money.config.MapDefinition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WorldResetRulesTest {

    @Test
    void resolveTemplateWorldReturnsNullWhenMapMissing() {
        assertNull(WorldResetRules.resolveTemplateWorld(null));
    }

    @Test
    void resolveTemplateWorldReturnsNullWhenTemplateBlank() {
        MapDefinition map = new MapDefinition(
                "id", "display", "world", "   ",
                2, 10, true,
                new MapDefinition.BorderSettings(0.5, 0.5, 200, 1, 1200, 600, 540, 2, 0, 10, 5),
                new MapDefinition.SpawnSettings(0.5, 70, 0.5, 25),
                new MapDefinition.MobSettings(false, 10, 2, 4, 16, 6.0, 3.0)
        );
        assertNull(WorldResetRules.resolveTemplateWorld(map));
    }

    @Test
    void resolveTemplateWorldReturnsTrimmedTemplate() {
        MapDefinition map = new MapDefinition(
                "id", "display", "world", "  lastwarGame0  ",
                2, 10, true,
                new MapDefinition.BorderSettings(0.5, 0.5, 200, 1, 1200, 600, 540, 2, 0, 10, 5),
                new MapDefinition.SpawnSettings(0.5, 70, 0.5, 25),
                new MapDefinition.MobSettings(false, 10, 2, 4, 16, 6.0, 3.0)
        );
        assertEquals("lastwarGame0", WorldResetRules.resolveTemplateWorld(map));
    }
}
