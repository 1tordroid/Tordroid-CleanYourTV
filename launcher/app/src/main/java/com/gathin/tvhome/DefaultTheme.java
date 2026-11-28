package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tordroid-CleanYourTV: the family theme as the theme a fresh install starts with, for people who install the APK
 * without a computer. On the first start with shared storage mounted, when no theme is on the TV yet
 * (no config.json in the launcher's files directory), the theme bundled in assets/default_theme is copied there,
 * exactly where tools/theme.sh would push it. It happens once: a theme pushed later, or tools/theme.sh --reset,
 * is never overwritten. The wallpapers are the CC0 drawings of themes/family (see assets/default_theme/CREDITS.md).
 */
final class DefaultTheme {
    private static final String TAG = "TvHome.DefaultTheme";
    private static final String ASSET_DIR = "default_theme";
    private static final String SEEDED = "default_theme_seeded";

    private DefaultTheme() {
    }

    static void seedOnce(Context ctx) {
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(Config.PERSONAL_LINE_PREFS, Context.MODE_PRIVATE);
            if (prefs.getBoolean(SEEDED, false)) return;
            if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) return;   // try next start
            File dir = Config.dir(ctx);
            if (dir == null) return;
            File config = new File(dir, Config.FILE_NAME);
            if (!config.exists()) copy(ctx.getAssets(), dir);
            prefs.edit().putBoolean(SEEDED, true).apply();
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "default theme not copied", e);
        }
    }

    private static void copy(AssetManager assets, File dir) throws IOException {
        String[] pictures = assets.list(ASSET_DIR + "/wallpapers");
        if (pictures != null && pictures.length > 0) {
            File walls = new File(dir, "wallpapers");
            if (!walls.isDirectory() && !walls.mkdirs()) throw new IOException("no " + walls);
            for (String name : pictures) {
                copyOne(assets, ASSET_DIR + "/wallpapers/" + name, new File(walls, name));
            }
        }
        // config.json last: until it is there, a failed copy leaves the TV on the built-in look.
        copyOne(assets, ASSET_DIR + "/" + Config.FILE_NAME, new File(dir, Config.FILE_NAME));
    }

    private static void copyOne(AssetManager assets, String from, File to) throws IOException {
        File part = new File(to.getPath() + ".part");
        try (InputStream in = assets.open(from); OutputStream out = new FileOutputStream(part)) {
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
        }
        if (!part.renameTo(to)) {
            part.delete();
            throw new IOException("could not write " + to);
        }
    }
}
