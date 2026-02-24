package org.money.money.match;

import org.money.money.Main;

public final class OpsLog {

    private OpsLog() {}

    /**
     * Formats consistent operational log context for runtime diagnostics.
     */
    public static String format(String flow, String world, String player, String reason, String message) {
        return "[Ops] flow=" + value(flow)
                + " world=" + value(world)
                + " player=" + value(player)
                + " reason=" + value(reason)
                + " msg=" + value(message);
    }

    public static void info(String flow, String world, String player, String reason, String message) {
        Main.getInstance().getLogger().info(format(flow, world, player, reason, message));
    }

    public static void warn(String flow, String world, String player, String reason, String message) {
        Main.getInstance().getLogger().warning(format(flow, world, player, reason, message));
    }

    private static String value(String value) {
        return value == null ? "-" : value;
    }
}
