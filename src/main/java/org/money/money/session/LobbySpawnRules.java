package org.money.money.session;

import org.money.money.config.MapDefinition;

public final class LobbySpawnRules {

    private LobbySpawnRules() {}

    /**
     * Returns true when map has a non-blank lobby spawn world configured.
     */
    public static boolean hasConfiguredLobbySpawn(MapDefinition mapDefinition) {
        return mapDefinition != null
                && mapDefinition.lobbySpawn != null
                && mapDefinition.lobbySpawn.world != null
                && !mapDefinition.lobbySpawn.world.isBlank();
    }

    /**
     * Resolves target lobby world using map-level lobbySpawn when available, else fallback world.
     */
    public static String resolveLobbyWorldName(MapDefinition mapDefinition, String fallbackWorldName) {
        if (hasConfiguredLobbySpawn(mapDefinition)) {
            return mapDefinition.lobbySpawn.world.trim();
        }
        return fallbackWorldName;
    }
}
