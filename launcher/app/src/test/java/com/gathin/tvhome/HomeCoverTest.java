package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

public class HomeCoverTest {
    @Test
    public void aFullHdHomeIsHeldAt720p() {
        assertArrayEquals(new int[] {1280, 720}, HomeCover.size(1920, 1080));
        assertArrayEquals(new int[] {1280, 720}, HomeCover.size(3840, 2160));
    }

    @Test
    public void aSmallHomeKeepsItsSize() {
        assertArrayEquals(new int[] {1280, 720}, HomeCover.size(1280, 720));
        assertArrayEquals(new int[] {960, 540}, HomeCover.size(960, 540));
    }

    @Test
    public void theCopyIsSavedOnceAndThenAtMostOnceAnHour() {
        org.junit.Assert.assertTrue(HomeCover.saveDue(0, 5));
        org.junit.Assert.assertFalse(HomeCover.saveDue(1000, 3_600_999));
        org.junit.Assert.assertTrue(HomeCover.saveDue(1000, 3_601_000));
    }
}
