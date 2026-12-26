package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LiveArtTest {
    @Test
    public void oneBirdSitsOnTheRightMostHeart() {
        float[] feet = LiveArt.perch(new int[][] {{124, 437, 25}, null, {878, 452, 25}, {486, 228, 21}}, 960, 540);
        assertEquals(835.9f, feet[0], 0.1f);
        assertEquals(232.1f, feet[1], 0.1f);
        assertEquals(null, LiveArt.perch(new int[0][], 960, 540));
    }

    @Test
    public void theBirdsTakeTheColourOfTheLines() {
        assertEquals(0xFFF08040, LiveArt.brightest(new int[] {0xFF301008, 0xFFF08040, 0xFF602010}));
        assertEquals(0xFFFFFFFF, LiveArt.brightest(new int[0]));
    }
}
