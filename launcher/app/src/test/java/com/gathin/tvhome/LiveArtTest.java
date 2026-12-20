package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LiveArtTest {
    @Test
    public void theHeartRestsBetweenBeats() {
        assertEquals(0f, LiveArt.beat(0f), 0.001f);
        assertTrue(LiveArt.beat(0.3f) > 0.9f);
        assertEquals(0f, LiveArt.beat(0.95f), 0.001f);
        for (float t = 0; t < 5; t += 0.01f) assertTrue(LiveArt.beat(t) >= 0f && LiveArt.beat(t) <= 1f);
    }

    @Test
    public void theLightRunsFromBeforeTheBoxToPastIt() {
        assertEquals(60f, LiveArt.pulseCentre(0f, 100, 400), 0.5f);
        assertEquals(300f, LiveArt.pulseCentre(1.75f, 100, 400), 0.5f);
        assertTrue(LiveArt.pulseCentre(3.49f, 100, 400) > 535f);
        assertEquals(60f, LiveArt.pulseCentre(3.5f, 100, 400), 0.5f);
    }

    @Test
    public void onlyTheRaysAboveTheSunSway() {
        assertTrue(LiveArt.ray(0, -25, 16, 33));
        assertFalse(LiveArt.ray(0, -10, 16, 33));   // the sun's own arc
        assertFalse(LiveArt.ray(0, -40, 16, 33));   // the heartbeat line further out
        assertFalse(LiveArt.ray(25, 0, 16, 33));    // the horizon beside it
    }

    @Test
    public void aLineStandsOutFromItsBackground() {
        int h = 60;
        int[] picture = new int[LiveArt.WORK * h];
        java.util.Arrays.fill(picture, 0xFF301008);
        for (int x = 0; x < LiveArt.WORK; x++) picture[30 * LiveArt.WORK + x] = 0xFFF08040;
        LiveArt.Lines lines = LiveArt.Lines.of(picture, h, 100, 0, 80, 60);
        assertTrue(lines.strength[30 * 80 + 40] > 150);
        assertEquals(0, lines.strength[5 * 80 + 40]);
        assertEquals(0xF08040, lines.color);
        assertTrue(lines.near(40, 31));
        assertFalse(lines.near(40, 10));
        assertEquals(0xFF301008, lines.background(40, 30));
    }

    @Test
    public void aStrokeThatLeavesTheAreaIsNotLoose() {
        int h = 40;
        int[] picture = new int[LiveArt.WORK * h];
        java.util.Arrays.fill(picture, 0xFF301008);
        for (int x = 110; x < 116; x++) picture[10 * LiveArt.WORK + x] = 0xFFF08040;   // a short ray
        for (int x = 100; x < 180; x++) picture[25 * LiveArt.WORK + x] = 0xFFF08040;   // a line passing through
        LiveArt.Lines lines = LiveArt.Lines.of(picture, h, 100, 0, 80, 40);
        boolean[] loose = lines.loose((x, y) -> x < 40);
        assertTrue(loose[10 * 80 + 12]);
        assertFalse(loose[25 * 80 + 12]);
    }

    @Test
    public void aRayThatTouchesANeighbourStillSways() {
        int h = 60;
        int[] picture = new int[LiveArt.WORK * h];
        java.util.Arrays.fill(picture, 0xFF301008);
        // Centre (140, 50). One loose ray straight up, one to the right whose end a line going up starts from.
        for (int y = 14; y < 24; y++) picture[y * LiveArt.WORK + 140] = 0xFFF08040;
        for (int x = 166; x < 176; x++) picture[50 * LiveArt.WORK + x] = 0xFFF08040;
        for (int y = 30; y <= 50; y++) picture[y * LiveArt.WORK + 176] = 0xFFF08040;
        LiveArt.Lines lines = LiveArt.Lines.of(picture, h, 100, 0, 90, 60);
        LiveArt.Lines.Area ring = (x, y) -> Math.hypot(x - 40, y - 50) < 40;
        boolean[] loose = lines.loose(ring);
        assertTrue(loose[18 * 90 + 40]);
        assertFalse(loose[50 * 90 + 70]);
        lines.touchingRays(loose, 40, 50, ring);
        assertTrue(loose[50 * 90 + 70]);     // the ray itself
        assertFalse(loose[44 * 90 + 76]);    // the line it touches
    }

    @Test
    public void aBoxOutsideThePictureIsRefused() {
        assertEquals(null, LiveArt.Lines.of(new int[LiveArt.WORK * 10], 10, 950, 0, 20, 5));
    }
}
