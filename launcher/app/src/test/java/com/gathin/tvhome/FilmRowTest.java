package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FilmRowTest {
    private static FilmRow.Film film(String pkg, String title, long seen) {
        return new FilmRow.Film(pkg, title, "", null, "intent:#Intent;end", title, seen, -1);
    }

    private static String titles(List<FilmRow.Film> films) {
        StringBuilder out = new StringBuilder();
        for (FilmRow.Film f : films) out.append(f.title).append(' ');
        return out.toString().trim();
    }

    @Test public void droidStreamComesFirstThenTheLatest() {
        List<FilmRow.Film> films = Arrays.asList(film("in.startv.hotstar", "newest", 900), film("com.tordroid.droidstream.tv", "old", 1),
                film("com.netflix.ninja", "middle", 500), film("com.tordroid.droidstream.tv", "newer", 7));
        assertEquals("newer old newest middle", titles(FilmRow.arrange(films, Collections.emptySet())));
    }

    @Test public void withoutDroidStreamTheOthersFillTheRow() {
        assertEquals("b a", titles(FilmRow.arrange(Arrays.asList(film("x.y", "a", 1), film("x.z", "b", 2)), Collections.emptySet())));
    }

    @Test public void aLookalikeNameIsNotDroidStream() {
        assertTrue(FilmRow.ours("com.tordroid.droidstream"));
        assertTrue(FilmRow.ours("com.tordroid.droidstream.tv"));
        assertFalse(FilmRow.ours("com.tordroid.droidstreamfake"));
    }

    @Test public void takenOutAndDoubleTitlesDoNotShowAndTheRowEnds() {
        List<FilmRow.Film> films = new ArrayList<>();
        for (int i = 0; i < 30; i++) films.add(film("x.y", "t" + i, i));
        films.add(film("x.y", "t29", 29));
        List<FilmRow.Film> shown = FilmRow.arrange(films, Collections.singleton("x.y|t28"));
        assertEquals(FilmRow.MOST, shown.size());
        assertEquals("t29", shown.get(0).title);
        assertEquals("t27", shown.get(1).title);
    }

    @Test public void progressAndEpisode() {
        assertEquals(50, FilmRow.progress(30, 60));
        assertEquals(100, FilmRow.progress(90, 60));
        assertEquals(-1, FilmRow.progress(5, 0));
        assertEquals("S2 E4", FilmRow.part("2", "4"));
        assertEquals("E4", FilmRow.part(null, "4"));
        assertEquals("", FilmRow.part("", null));
    }

    @Test public void postersAreReadAtTheSizeOfTheirCard() {
        assertEquals(4, FilmRowActivity.sample(1000, 1500, 200, 296));
        assertEquals(1, FilmRowActivity.sample(300, 450, 200, 296));
    }
}
