package org.money.money.match;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpsLogTest {

    @Test
    void formatIncludesAllContextFields() {
        String line = OpsLog.format("queue_start", "arena_1", "Steve", "map_not_found", "using fallback");
        assertEquals("[Ops] flow=queue_start world=arena_1 player=Steve reason=map_not_found msg=using fallback", line);
    }

    @Test
    void formatReplacesNullsWithDash() {
        String line = OpsLog.format(null, null, null, null, null);
        assertEquals("[Ops] flow=- world=- player=- reason=- msg=-", line);
    }
}
