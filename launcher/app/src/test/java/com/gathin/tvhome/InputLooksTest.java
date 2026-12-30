package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class InputLooksTest {
    @Test
    public void theOwnersNameStandsBeforeThePort() {
        assertEquals("PlayStation \u00B7 HDMI 1", InputLooks.label("PlayStation", "HDMI 1", "Sony \u00B7 HDMI 1"));
        assertEquals("Sony \u00B7 HDMI 1", InputLooks.label(null, "HDMI 1", "Sony \u00B7 HDMI 1"));
        assertEquals("HDMI 1", InputLooks.label("HDMI 1", "HDMI 1", "HDMI 1"));
    }

    @Test
    public void aNameStaysWithThePortUnlessDevicesShareIt() {
        assertEquals("port", InputLooks.key("port", "device", 1));
        assertEquals("device", InputLooks.key("port", "device", 2));
    }

    @Test
    public void aNameIsTrimmedAndCut() {
        assertEquals("", TileLooks.clean(null));
        assertEquals("", TileLooks.clean("  "));
        assertEquals("Xbox", TileLooks.clean(" Xbox "));
        assertEquals(TileLooks.MAX_NAME, TileLooks.clean(new String(new char[90]).replace('\0', 'a')).length());
    }
}
