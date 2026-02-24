package org.money.money.session;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HubCoordinatesTest {

    @Test
    void hasExpectedLobbyCoordinates() {
        assertEquals("world", HubCoordinates.WORLD);
        assertEquals(106.0, HubCoordinates.X);
        assertEquals(75.0, HubCoordinates.Y);
        assertEquals(-185.0, HubCoordinates.Z);
    }
}
