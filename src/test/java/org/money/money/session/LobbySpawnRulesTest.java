package org.money.money.session;

import org.junit.jupiter.api.Test;
import org.money.money.config.MapDefinition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LobbySpawnRulesTest {

    @Test
    void hasConfiguredLobbySpawnReturnsFalseWhenMissing() {
        MapDefinition map = baseMap(null);
        assertFalse(LobbySpawnRules.hasConfiguredLobbySpawn(map));
    }

    @Test
    void hasConfiguredLobbySpawnReturnsTrueWhenPresent() {
        MapDefinition map = baseMap(new MapDefinition.LobbySpawnSettings("world", 10, 64, -12, 0, 0));
        assertTrue(LobbySpawnRules.hasConfiguredLobbySpawn(map));
    }

    @Test
    void resolveLobbyWorldNameUsesConfiguredValue() {
        MapDefinition map = baseMap(new MapDefinition.LobbySpawnSettings("hub_world", 10, 64, -12, 0, 0));
        assertEquals("hub_world", LobbySpawnRules.resolveLobbyWorldName(map, "world"));
    }

    @Test
    void resolveLobbyWorldNameFallsBackWhenMissing() {
        MapDefinition map = baseMap(null);
        assertEquals("world", LobbySpawnRules.resolveLobbyWorldName(map, "world"));
    }

    private static MapDefinition baseMap(MapDefinition.LobbySpawnSettings lobbySpawn) {
        return new MapDefinition(
                "id",
                "display",
                "arena_world",
                "template_world",
                2,
                10,
                true,
                lobbySpawn,
                new MapDefinition.BorderSettings(0.5, 0.5, 200, 1, 1200, 600, 540, 2, 0, 10, 5),
                new MapDefinition.SpawnSettings(0.5, 70, 0.5, 25),
                new MapDefinition.MobSettings(false, 10, 2, 4, 16, 6.0, 3.0)
        );
    }
}
