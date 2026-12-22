package com.gathin.tvhome;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tordroid-CleanYourTV: a copy of the theme's pictures in the app's own storage. A TV starts Home before its shared
 * storage can be read (about 10 s on a Xiaomi TV X Pro 43), and Home stood there without a wallpaper until then.
 */
final class ThemeCopy {
    /** Larger collections are copied up to here; what fits is enough for the first seconds. */
    static final long MAX_BYTES = 12L * 1024 * 1024;
    private static final String[] SINGLES = {Config.WALLPAPER_NAME, "wallpapers/" + WallpaperCaptions.FILE_NAME};

    private ThemeCopy() {
    }

    static File dir(Context ctx) {
        return new File(ctx.getFilesDir(), "theme_copy");
    }

    /** Whether a file missing from {@code theme} is really missing: "mounted" alone is not enough while a TV starts. */
    static boolean readable(boolean mounted, File theme) {
        return mounted && theme != null && theme.list() != null;
    }

    /** The copied files of a theme folder by relative name, up to {@link #MAX_BYTES} in all. */
    private static Map<String, File> files(File theme) {
        Map<String, File> found = new LinkedHashMap<>();
        for (String name : SINGLES) {
            File f = new File(theme, name);
            if (f.isFile() && f.length() <= MAX_BYTES) found.put(name, f);
        }
        for (File f : WallpaperRotation.images(new File(theme, "wallpapers"))) found.put("wallpapers/" + f.getName(), f);
        long total = 0;
        for (java.util.Iterator<File> it = found.values().iterator(); it.hasNext(); ) {
            long length = it.next().length();
            if (total + length > MAX_BYTES) it.remove();
            else total += length;
        }
        return found;
    }

    private static boolean same(File a, File b) {
        return b != null && a.length() == b.length() && a.lastModified() / 1000 == b.lastModified() / 1000;
    }

    /** Whether the copy holds every picture of the theme, unchanged, so a Home built from it needs no rebuild. */
    static boolean current(File theme, File copy) {
        int all = WallpaperRotation.images(new File(theme, "wallpapers")).size();
        for (String name : SINGLES) if (new File(theme, name).isFile()) all++;
        Map<String, File> theirs = files(theme), ours = files(copy);
        if (theirs.size() != all || ours.size() != all) return false;
        for (Map.Entry<String, File> e : theirs.entrySet()) if (!same(e.getValue(), ours.get(e.getKey()))) return false;
        return true;
    }

    /** Brings the copy up to date. Slow: off the main thread. A picture that fails to copy is left for the next start. */
    static synchronized void refresh(File theme, File copy) {
        Map<String, File> theirs = files(theme);
        if (theme.list() == null) return;   // the storage went away meanwhile: what we have stays
        for (Map.Entry<String, File> e : files(copy).entrySet()) if (!theirs.containsKey(e.getKey())) e.getValue().delete();
        for (Map.Entry<String, File> e : theirs.entrySet()) {
            File from = e.getValue(), to = new File(copy, e.getKey());
            if (!(to.isFile() && same(from, to))) copyOne(from, to);
        }
    }

    private static void copyOne(File from, File to) {
        File folder = to.getParentFile(), part = new File(to.getPath() + ".part");
        if (!folder.isDirectory() && !folder.mkdirs()) return;
        long stamp = from.lastModified();
        try (InputStream in = new FileInputStream(from); OutputStream out = new FileOutputStream(part)) {
            byte[] buffer = new byte[16 * 1024];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        } catch (IOException unreadable) {
            part.delete();
            return;
        }
        part.setLastModified(stamp);
        // rename() replaces the old file on Android; the unit tests also run on Windows, where it does not.
        if (!part.renameTo(to) && !(to.delete() && part.renameTo(to))) part.delete();
    }
}
