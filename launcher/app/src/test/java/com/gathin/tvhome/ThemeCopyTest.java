package com.gathin.tvhome;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;

import static org.junit.Assert.*;

/** ThemeCopy: the pictures Home shows while the TV's storage cannot be read yet. */
public class ThemeCopyTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();
    private File theme, copy;

    @Before public void folders() throws Exception {
        theme = tmp.newFolder("theme");
        copy = new File(tmp.getRoot(), "copy");
        assertTrue(new File(theme, "wallpapers").mkdir());
        write("wallpapers/morning.jpg", "sun");
        write("wallpapers/night.jpg", "moon");
    }

    private void write(String name, String text) throws Exception {
        Files.write(new File(theme, name).toPath(), text.getBytes("UTF-8"));
    }

    private String copied(String name) throws Exception {
        return new String(Files.readAllBytes(new File(copy, name).toPath()), "UTF-8");
    }

    @Test public void refreshCopiesThePicturesAndIsThenCurrent() throws Exception {
        assertFalse(ThemeCopy.current(theme, copy));
        ThemeCopy.refresh(theme, copy);
        assertEquals("sun", copied("wallpapers/morning.jpg"));
        assertEquals("moon", copied("wallpapers/night.jpg"));
        assertTrue(ThemeCopy.current(theme, copy));
    }

    @Test public void aChangedAddedOrRemovedPictureIsNoticedAndFollowed() throws Exception {
        ThemeCopy.refresh(theme, copy);
        write("wallpapers/night.jpg", "new moon");
        write("wallpaper.jpg", "single");
        assertTrue(new File(theme, "wallpapers/morning.jpg").delete());
        assertFalse(ThemeCopy.current(theme, copy));
        ThemeCopy.refresh(theme, copy);
        assertEquals("new moon", copied("wallpapers/night.jpg"));
        assertEquals("single", copied("wallpaper.jpg"));
        assertFalse(new File(copy, "wallpapers/morning.jpg").exists());
        assertTrue(ThemeCopy.current(theme, copy));
    }

    @Test public void aPictureReplacedWhileItIsCopiedIsNotKept() throws Exception {
        File from = new File(theme, "wallpapers/night.jpg"), part = tmp.newFile("night.part");
        Files.write(part.toPath(), "moon".getBytes("UTF-8"));
        assertTrue(from.setLastModified(1_000_000_000_000L));
        assertTrue(ThemeCopy.whole(part, from, 4, 1_000_000_000_000L));
        write("wallpapers/night.jpg", "star");   // the same length, a new date
        assertFalse(ThemeCopy.whole(part, from, 4, 1_000_000_000_000L));
        assertTrue(from.setLastModified(1_000_000_000_000L));
        Files.write(part.toPath(), "mo".getBytes("UTF-8"));   // cut short
        assertFalse(ThemeCopy.whole(part, from, 4, 1_000_000_000_000L));
    }

    @Test public void aFailedReadIsNotAMissingFile() {
        assertTrue(ThemeCopy.answers(() -> new ByteArrayInputStream(new byte[20000])));
        assertTrue(ThemeCopy.answers(() -> { throw new NoSuchFileException("config.json"); }));
        assertFalse(ThemeCopy.answers(() -> { throw new IOException("EACCES"); }));
        assertFalse(ThemeCopy.answers(() -> new InputStream() {
            private int left = 10;
            @Override public int read() throws IOException {
                if (left-- > 0) return 'x';
                throw new IOException("EIO");
            }
            @Override public int read(byte[] b, int off, int len) throws IOException {
                b[off] = (byte) read();
                return 1;
            }
        }));
    }

    @Test public void aThemeWithReadableSettingsOrAFolderInTheirPlaceIsReadable() throws Exception {
        write("config.json", "{}");
        assertTrue(new File(theme, "theme_revision").mkdir());
        assertTrue(ThemeCopy.readable(true, theme));
    }

    @Test public void storageThatCannotBeReadLeavesTheCopyAlone() throws Exception {
        ThemeCopy.refresh(theme, copy);
        ThemeCopy.refresh(new File(tmp.getRoot(), "gone"), copy);
        assertEquals("sun", copied("wallpapers/morning.jpg"));
    }

    @Test public void onlyAFolderThatListsCountsAsReadable() {
        assertTrue(ThemeCopy.readable(true, theme));
        assertFalse(ThemeCopy.readable(false, theme));
        assertFalse(ThemeCopy.readable(true, new File(tmp.getRoot(), "gone")));
        assertFalse(ThemeCopy.readable(true, null));
    }

    @Test public void aStorageThatDoesNotAnswerIsNotWaitedForTwice() throws Exception {
        java.util.concurrent.CountDownLatch mounted = new java.util.concurrent.CountDownLatch(1);
        assertFalse(ThemeCopy.ask(() -> {
            mounted.await();
            return true;
        }, 50));
        long start = System.nanoTime();
        assertFalse(ThemeCopy.ask(() -> true, 60_000));   // the first question is still open
        assertTrue(System.nanoTime() - start < 5_000_000_000L);
        mounted.countDown();
        for (int i = 0; i < 200 && !ThemeCopy.ask(() -> true, 5_000); i++) Thread.sleep(10);
        assertTrue(ThemeCopy.ask(() -> true, 5_000));
        assertFalse(ThemeCopy.ask(() -> false, 5_000));
    }

    @Test public void aThemeWithNoPicturesHasNothingToWaitFor() throws Exception {
        assertTrue(ThemeCopy.current(tmp.newFolder("plain"), copy));
    }

    @Test public void replaceWritesOnlyWhatChangedAndLeavesNoHalfFile() throws Exception {
        File kept = new File(tmp.getRoot(), "config.json");
        ThemeCopy.replace(kept, "one".getBytes("UTF-8"));
        assertTrue(kept.setLastModified(1_000_000_000_000L));
        ThemeCopy.replace(kept, "one".getBytes("UTF-8"));
        assertEquals(1_000_000_000_000L, kept.lastModified());
        ThemeCopy.replace(kept, "two".getBytes("UTF-8"));
        assertEquals("two", new String(Files.readAllBytes(kept.toPath()), "UTF-8"));
        assertFalse(new File(tmp.getRoot(), "config.json.part").exists());
    }
}
