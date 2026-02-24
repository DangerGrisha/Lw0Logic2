package org.money.money.match;

public final class QueueRules {

    private QueueRules() {}

    /**
     * Keeps minimum players in a valid range to prevent impossible/invalid queue rules from config.
     */
    public static int normalizeMinPlayers(int configuredMinPlayers) {
        return Math.max(1, configuredMinPlayers);
    }
}
