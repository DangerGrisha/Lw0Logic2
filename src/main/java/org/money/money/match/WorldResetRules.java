package org.money.money.match;

import org.money.money.config.MapDefinition;

public final class WorldResetRules {

    private WorldResetRules() {}

    /**
     * Resolves template world name used for clone operations.
     * Returns {@code null} when the map or template value is missing/blank.
     */
    public static String resolveTemplateWorld(MapDefinition mapDefinition) {
        if (mapDefinition == null || mapDefinition.templateWorld == null) return null;

        String normalized = mapDefinition.templateWorld.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
