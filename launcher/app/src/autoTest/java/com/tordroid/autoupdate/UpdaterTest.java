package com.tordroid.autoupdate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UpdaterTest {

    private static final String SHA = "1b1d82615bf002a20b0f68d3e4837d109a696d6a1c9ec5fe952ea5c9d68afd79";
    private static final String APK = Updater.DOWNLOADS + "v3.7.0-tordroid.8/Tordroid-CleanYourTV-Auto-3.7.0-tordroid.8.apk";

    @Test
    public void installsOnlyANewerBuildFromThisFork() {
        assertTrue(Updater.shouldInstall(22, 23, APK, SHA));
        assertFalse("same version", Updater.shouldInstall(22, 22, APK, SHA));
        assertFalse("older", Updater.shouldInstall(23, 22, APK, SHA));
        assertFalse("other repo", Updater.shouldInstall(22, 23,
                "https://github.com/someone/else/releases/download/v1/x.apk", SHA));
        assertFalse("plain http", Updater.shouldInstall(22, 23, APK.replace("https:", "http:"), SHA));
        assertFalse("path trick", Updater.shouldInstall(22, 23, Updater.DOWNLOADS + "../../evil/x.apk", SHA));
        assertFalse("userinfo trick", Updater.shouldInstall(22, 23, Updater.DOWNLOADS + "x@evil.example/x.apk", SHA));
        assertFalse("not an apk", Updater.shouldInstall(22, 23, Updater.DOWNLOADS + "v1/notes.txt", SHA));
        assertFalse("bad sha", Updater.shouldInstall(22, 23, APK, "1234"));
        assertFalse("no sha", Updater.shouldInstall(22, 23, APK, null));
    }

    @Test
    public void skipHidesTheSameVersionForThreeDays() {
        long at = 1_000_000L;
        assertTrue(Updater.skipped(35, 35, at, at + Updater.SKIP_MS - 1));
        assertFalse(Updater.skipped(35, 35, at, at + Updater.SKIP_MS));
        assertFalse("a still newer version", Updater.skipped(36, 35, at, at + 1));
        assertFalse("clock set backwards", Updater.skipped(35, 35, at, at - 1));
        assertFalse("never skipped", Updater.skipped(35, 0, 0, at));
    }

    @Test
    public void sha256MatchesTheKnownValue() throws Exception {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", Updater.sha256(new byte[0]));
    }

    @Test
    public void waitsLongerAfterEachFailureInARow() {
        assertEquals(Updater.RETRY_MS, Updater.retryAfter(1));
        assertEquals(2 * Updater.RETRY_MS, Updater.retryAfter(2));
        assertEquals(4 * Updater.RETRY_MS, Updater.retryAfter(3));
        assertEquals(4 * Updater.RETRY_MS, Updater.retryAfter(Integer.MAX_VALUE));
    }
}
