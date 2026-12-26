package com.gathin.tvhome;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BoosterTest {
    @Test
    public void recentAppsComeNewestFirstWithoutTheLauncher() {
        Map<String, Object> opened = new HashMap<>();
        opened.put("a.old", 1L);
        opened.put("b.new", 9L);
        opened.put("c.mid", 5L);
        opened.put("own", 10L);
        opened.put("broken", "text");
        assertEquals(Arrays.asList("b.new", "c.mid", "a.old"), Booster.recent(opened, Collections.emptyMap(), "own", 1000));
        assertEquals(Collections.emptyList(), Booster.recent(Collections.emptyMap(), Collections.emptyMap(), "own", 1000));
    }

    @Test
    public void aClosedAppComesBackOnlyWhenItIsOpenedAgain() {
        Map<String, Object> opened = new HashMap<>(), closed = new HashMap<>();
        opened.put("shut", 5L);
        opened.put("again", 9L);
        closed.put("closed:shut", 6L);
        closed.put("closed:again", 8L);
        assertEquals(Collections.singletonList("again"), Booster.recent(opened, closed, "own", 1000));
    }

    @Test
    public void onlyTheExactButtonIsPressed() {
        assertTrue(AppCloser.same(" Force Stop ", "Force stop"));
        assertFalse(AppCloser.same("Force stop this app?", "Force stop"));
        assertFalse(AppCloser.same(null, "OK"));
    }

    @Test
    public void theFamilyIsNeverEnded() {
        assertTrue(Booster.family("com.tordroid.droidstream.tv"));
        assertFalse(Booster.family("com.google.android.youtube.tv"));
    }

    @Test
    public void anAppIsDueByItsOwnTimeOrTheRuleForAll() {
        long hour = 3_600_000L;
        assertTrue(Booster.due(0, 6 * hour, 360, Booster.AS_ALL));
        assertFalse(Booster.due(0, 6 * hour - 1, 360, Booster.AS_ALL));
        assertFalse(Booster.due(0, 100 * hour, 0, Booster.AS_ALL));
        assertFalse(Booster.due(0, 100 * hour, 360, Booster.NEVER));
        assertTrue(Booster.due(0, hour / 2, 0, 30));
    }

    @Test
    public void anOwnTimeStaysBetweenFiveMinutesAndAWeek() {
        assertEquals(150, Booster.ownMinutes(2, 30));
        assertEquals(5, Booster.ownMinutes(0, 0));
        assertEquals(7 * 24 * 60, Booster.ownMinutes(168, 55));
    }

    @Test
    public void homeAndTheMapperAreNeverOffered() {
        java.util.Map<String, Object> opened = new java.util.HashMap<>();
        opened.put("own", 5L);
        opened.put("com.tordroid.remotemapper", 6L);
        opened.put("film", 7L);
        assertEquals(java.util.Collections.singletonList("film"), Booster.recent(opened, new java.util.HashMap<>(), "own", 1000));
    }

    @Test
    public void aClosingTimeInTheFutureHidesNothing() {
        java.util.Map<String, Object> opened = new java.util.HashMap<>(), saved = new java.util.HashMap<>();
        opened.put("film", 100L);
        saved.put("closed:film", 5000L);
        assertEquals(java.util.Collections.singletonList("film"), Booster.recent(opened, saved, "own", 200));
        assertEquals(java.util.Collections.emptyList(), Booster.recent(opened, saved, "own", 6000));
    }
}
