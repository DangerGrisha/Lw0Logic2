package org.money.money.session;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HubCoordinatesTest {

    @Test
    void hasExpectedLobbyCoordinates() {
        assertEquals("world", HubCoordinates.WORLD);
        assertEquals(258.0, HubCoordinates.X);
        assertEquals(47.0, HubCoordinates.Y);
        assertEquals(-154.0, HubCoordinates.Z);
    }
}
