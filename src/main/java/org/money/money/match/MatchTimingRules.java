package org.money.money.match;

import org.money.money.config.MapDefinition;

public final class MatchTimingRules {

    private static final int DEFAULT_MATCH_SECONDS = 20 * 60;

    private MatchTimingRules() {}

    /**
     * Returns the effective match duration, preferring map border total seconds and falling back safely.
     */
    public static int resolveMatchSeconds(MapDefinition mapDefinition) {
        if (mapDefinition == null || mapDefinition.border == null) {
            return DEFAULT_MATCH_SECONDS;
        }
        return Math.max(1, mapDefinition.border.totalSeconds);
    }
}
