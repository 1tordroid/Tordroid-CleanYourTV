package com.gathin.tvhome;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Tordroid-CleanYourTV: the posters of Continue watching that came from the web, kept at the size they are shown in, so
 * the page is complete at once and a source that is down costs nothing. Bounded by age and by size; gone when the row
 * is switched off.
 */
final class PosterCache {
    /** Younger than this is not fetched again. */
    static final long FRESH_MS = 7L * 24 * 60 * 60 * 1000;
    /** Older than this is thrown away. */
    static final long KEEP_MS = 30L * 24 * 60 * 60 * 1000;
    static final long MAX_BYTES = 4L * 1024 * 1024;

    private PosterCache() {
    }

    static File dir(android.content.Context ctx) {
        return new File(ctx.getCacheDir(), "posters");
    }

    /** One file per address; the address itself is not in the name. */
    static File file(File dir, String address) {
        try {
            StringBuilder name = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(address.getBytes(StandardCharsets.UTF_8))) {
                name.append(String.format("%02x", b));
            }
            return new File(dir, name.toString());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);   // every Android has SHA-256
        }
    }

    /** A clock set backwards counts as old. */
    static boolean fresh(File file, long now) {
        long age = now - file.lastModified();
        return file.isFile() && age >= 0 && age < FRESH_MS;
    }

    /** Drops what is too old, then the oldest until the rest fits. */
    static void tidy(File dir, long now) {
        File[] files = dir.listFiles();
        if (files == null) return;
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        long total = 0;
        for (File file : files) {
            total += file.length();
            //noinspection ResultOfMethodCallIgnored
            if (now - file.lastModified() > KEEP_MS || total > MAX_BYTES) file.delete();
        }
    }

    static void clear(File dir) {
        File[] files = dir.listFiles();
        //noinspection ResultOfMethodCallIgnored
        if (files != null) for (File file : files) file.delete();
    }
}
