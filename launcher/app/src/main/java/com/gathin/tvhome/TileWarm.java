package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.List;

/**
 * Tordroid-CleanYourTV: right after a TV restart, opening every app for its tile's name and picture held Home up for
 * about 3 s (Xiaomi TV X Pro 43), all of it waiting for the disk. The Home button helper is running some seconds before
 * Home is made, so the same things are loaded there, on a thread of their own; Android then answers Home from memory.
 */
final class TileWarm {
    /** Only while the TV starts: later the disk is quick, and this process may be running for its helper alone. */
    private static final long STARTING_MS = 3 * 60_000L;
    private static boolean begun;
    private static volatile boolean over;

    private TileWarm() {
    }

    static synchronized void begin(Context context) {
        if (begun || SystemClock.elapsedRealtime() > STARTING_MS) return;
        begun = true;
        Context app = context.getApplicationContext();
        new Thread(() -> load(app), "TileWarm").start();
    }

    /** The tiles are made: nothing more to prepare. */
    static void done() {
        over = true;
    }

    private static void load(Context app) {
        List<Drawable> held = new ArrayList<>();   // Android remembers a picture only while somebody holds it
        try {
            PackageManager pm = app.getPackageManager();
            for (ResolveInfo ri : pm.queryIntentActivities(
                    new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) {
                if (over) return;
                if (ri.activityInfo == null) continue;
                ri.loadLabel(pm);
                Drawable picture = AppAdapter.loadBanner(app, pm, ri);
                held.add(picture != null ? picture : ri.loadIcon(pm));
            }
            for (int i = 0; i < 60 && !over; i++) SystemClock.sleep(500);
        } catch (RuntimeException | OutOfMemoryError notNow) {
            // Home loads the tiles itself, as always.
        } finally {
            held.clear();
        }
    }
}
