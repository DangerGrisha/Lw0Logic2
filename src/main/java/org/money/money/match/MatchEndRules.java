package org.money.money.match;

import org.money.money.world.WorldState;

public final class MatchEndRules {

    private MatchEndRules() {}

    /**
     * Returns true when end flow should be skipped because it is already in progress
     * and current call is not forced.
     */
    public static boolean shouldSkipEnd(WorldState currentState, boolean force) {
        return !force && currentState == WorldState.RESTARTING;
    }
}
