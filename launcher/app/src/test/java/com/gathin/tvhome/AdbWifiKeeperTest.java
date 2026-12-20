package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AdbWifiKeeperTest {
    private static final String HOME = "192.168.8.0/24 via 192.168.8.1";

    @Test
    public void anAddressMapsToItsNetwork() {
        assertEquals("192.168.8.0/24", AdbWifiKeeper.networkOf(new byte[] {(byte) 192, (byte) 168, 8, 123}, 24));
        assertEquals("10.0.0.0/8", AdbWifiKeeper.networkOf(new byte[] {10, 1, 2, 3}, 8));
        assertEquals("172.16.4.0/22", AdbWifiKeeper.networkOf(new byte[] {(byte) 172, 16, 7, (byte) 200}, 22));
        assertNull(AdbWifiKeeper.networkOf(new byte[] {1, 2, 3}, 24));
        assertNull(AdbWifiKeeper.networkOf(new byte[] {1, 2, 3, 4}, 33));
    }

    @Test
    public void onlyTheHomeNetworkTurnsItOn() {
        assertTrue(AdbWifiKeeper.shouldTurnOn(HOME, HOME, 0));
        assertFalse(AdbWifiKeeper.shouldTurnOn(HOME, "192.168.1.0/24 via 192.168.1.1", 0));
        assertFalse(AdbWifiKeeper.shouldTurnOn(HOME, null, 0));          // not on Wi-Fi
        assertFalse(AdbWifiKeeper.shouldTurnOn("", HOME, 0));            // switched off
        assertFalse(AdbWifiKeeper.shouldTurnOn(HOME, HOME, 1));          // already on
    }

    @Test
    public void aNetworkNeedsBothItsRangeAndItsRouter() {
        assertEquals(HOME, AdbWifiKeeper.key("192.168.8.0/24", "192.168.8.1"));
        assertNull(AdbWifiKeeper.key(null, "192.168.8.1"));
        assertNull(AdbWifiKeeper.key("192.168.8.0/24", null));
    }
}
