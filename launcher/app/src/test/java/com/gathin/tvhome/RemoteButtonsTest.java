package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RemoteButtonsTest {
    @Test
    public void aButtonOpensTheOtherAppOncePerPress() {
        assertTrue(RemoteButtons.replaces("tv.plus", null, null, 1500));
        assertFalse("the second window of one press", RemoteButtons.replaces("tv.plus", null, null, 1499));
        assertFalse("opened from its own tile", RemoteButtons.replaces("tv.plus", "tv.plus", null, 60_000));
        assertTrue("another app was opened from Home", RemoteButtons.replaces("tv.plus", "youtube", null, 60_000));
        assertFalse("two buttons that point at each other", RemoteButtons.replaces("b", null, "b", 60_000));
    }

    @Test
    public void aPhotoIsReadSmallAndCroppedToTheTile() {
        assertEquals(1, TileLooks.sample(480, 270));
        assertEquals(1, TileLooks.sample(100, 100));
        assertEquals(8, TileLooks.sample(4000, 3000));
        assertArrayEquals(new int[] {0, 0, 1920, 1080}, TileLooks.crop(1920, 1080));
        assertArrayEquals(new int[] {0, 219, 1000, 782}, TileLooks.crop(1000, 1001));
        assertArrayEquals(new int[] {711, 0, 2489, 1000}, TileLooks.crop(3200, 1000));
    }

    @Test
    public void whatIsNewShowsOnceAfterAnUpdateOnly() {
        assertTrue("updated from a version that kept no note", WhatsNew.due(31, 0, true, 31));
        assertTrue(WhatsNew.due(31, 30, true, 31));
        assertFalse("seen", WhatsNew.due(31, 31, true, 31));
        assertFalse("first install", WhatsNew.due(31, 0, false, 31));
        assertFalse("nothing written for this version", WhatsNew.due(32, 31, true, 31));
    }
}
