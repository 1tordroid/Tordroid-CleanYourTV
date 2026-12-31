package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class PosterCacheTest {
    private static final long NOW = 1_800_000_000_000L;
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    private File poster(String url, long age, long size) throws IOException {
        File file = PosterCache.file(folder.getRoot(), url);
        try (RandomAccessFile out = new RandomAccessFile(file, "rw")) {
            out.setLength(size);
        }
        assertTrue(file.setLastModified(NOW - age));
        return file;
    }

    @Test
    public void oneFilePerAddressWithoutTheAddressInItsName() {
        File a = PosterCache.file(folder.getRoot(), "https://x.example/a.jpg");
        assertEquals(a, PosterCache.file(folder.getRoot(), "https://x.example/a.jpg"));
        assertNotEquals(a, PosterCache.file(folder.getRoot(), "https://x.example/b.jpg"));
        assertTrue(a.getName().matches("[0-9a-f]{64}"));
    }

    @Test
    public void freshForAWeek() throws IOException {
        assertTrue(PosterCache.fresh(poster("a", 1000, 10), NOW));
        assertFalse(PosterCache.fresh(poster("b", PosterCache.FRESH_MS, 10), NOW));
        assertFalse("clock set backwards", PosterCache.fresh(poster("c", -60_000, 10), NOW));
        assertFalse("not there", PosterCache.fresh(new File(folder.getRoot(), "none"), NOW));
    }

    @Test
    public void dropsTheOldThenTheOldestThatDoNotFit() throws IOException {
        File old = poster("old", PosterCache.KEEP_MS + 5000, 10);
        File first = poster("first", 1000, PosterCache.MAX_BYTES / 2);
        File second = poster("second", 2000, PosterCache.MAX_BYTES / 2);
        File third = poster("third", 3000, 10);
        PosterCache.tidy(folder.getRoot(), NOW);
        assertFalse(old.exists());
        assertTrue(first.exists());
        assertTrue(second.exists());
        assertFalse(third.exists());
        PosterCache.clear(folder.getRoot());
        assertEquals(0, folder.getRoot().list().length);
        PosterCache.tidy(new File(folder.getRoot(), "missing"), NOW);
    }
}
