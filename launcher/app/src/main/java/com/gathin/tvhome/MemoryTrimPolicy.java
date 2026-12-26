package com.gathin.tvhome;

import android.content.ComponentCallbacks2;

/** Memory that affects the picture is released only when Home is not on screen. */
final class MemoryTrimPolicy {
    private MemoryTrimPolicy() {
    }

    static boolean shouldRelease(int level, boolean homeStarted) {
        if (homeStarted) return false;
        return level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND
                || level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW
                || level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL;
    }

    /**
     * The tiles' artwork goes only when the process is about to be killed. It is a few MB, and loading it again opens
     * every app's APK on the main thread: 1.6 s on the way back to Home on a 2 GB MiTV-MZTU0 short of memory.
     */
    static boolean shouldReleaseTiles(int level, boolean homeStarted) {
        return !homeStarted && level >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE;
    }
}
