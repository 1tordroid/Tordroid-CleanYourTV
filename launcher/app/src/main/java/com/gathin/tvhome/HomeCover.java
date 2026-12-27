package com.gathin.tvhome;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.View;
import android.view.Window;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;

/**
 * Tordroid-CleanYourTV: a picture of Home as it last looked. HomeRedirectService lays it over the screen from a
 * Home press until Home itself is back in front, so Google TV's home, which Android starts first on sets where
 * it outranks every other launcher, is not seen on the way.
 *
 * Taken when Home leaves the front, with PixelCopy, because the wallpaper is a hardware bitmap that a software
 * canvas cannot draw. Held at no more than 1280 pixels wide: it is on screen for a moment only.
 */
final class HomeCover {
    private static final int MAX_WIDTH = 1280;
    private static volatile Bitmap picture;
    private static WeakReference<Activity> front = new WeakReference<>(null);

    private HomeCover() {
    }

    /** The last picture of Home, or null before Home was ever left. Never recycled: a cover may be showing it. */
    static Bitmap picture() {
        return picture;
    }

    /** Home is in front (onResume): the window to copy when Home is pressed on Home itself. */
    static void front(Activity home) {
        front = new WeakReference<>(home);
    }

    /** Home pressed while Home is in front: take the picture now, then run done. Main thread. */
    static void captureFront(Runnable done) {
        Activity home = front.get();
        if (home != null) capture(home, done);
    }

    /** Called first in Home's onPause, while its window still has the frame the owner was looking at. */
    static void capture(Activity home, Runnable done) {
        try {
            Window window = home.getWindow();
            View decor = window == null ? null : window.peekDecorView();
            if (decor == null || decor.getWidth() <= 0 || decor.getHeight() <= 0) return;
            int[] size = size(decor.getWidth(), decor.getHeight());
            Bitmap into = Bitmap.createBitmap(size[0], size[1], Bitmap.Config.ARGB_8888);
            PixelCopy.request(window, into, result -> {
                if (result != PixelCopy.SUCCESS) return;
                picture = into;
                save(home.getApplicationContext(), into);
                if (done != null) done.run();
            }, new Handler(Looper.getMainLooper()));
        } catch (RuntimeException | OutOfMemoryError ignored) {
            // No picture this time: the previous one stays, or the helper goes without a cover.
        }
    }

    private static final String FILE = "home_cover", PREFS = "home_cover";
    private static final long SAVE_EVERY_MS = 60 * 60_000L;
    /** Made on first use: the JVM tests load this class without Android. */
    private static Handler dayTimer;
    private static long savedUptime;
    private static String savedMood = "";
    private static volatile String pictureMood = "";
    /** The time of day of the picture Home shows; it follows the clock up to a minute later. */
    private static String homeMood = "";

    static void homeShows(String mood) {
        homeMood = mood;
    }

    /**
     * Copies in the app's own storage, one for each time of day the theme has pictures for, for when Android ends this
     * process to free memory, and for when the wallpaper changes while another app is open. Only one is ever in memory.
     * Written at most once an hour, a while after the app that was opened has started, so it costs that app nothing.
     */
    private static void save(Context app, Bitmap bitmap) {
        long now = SystemClock.uptimeMillis();
        String mood = homeMood;
        pictureMood = mood;
        followDay(app);
        if (mood.equals(savedMood) && !saveDue(savedUptime, now)) return;
        savedUptime = now;
        savedMood = mood;
        Thread writer = new Thread(() -> {
            SystemClock.sleep(8000);
            File file = file(app, mood), part = new File(file.getPath() + ".part");
            try (FileOutputStream out = new FileOutputStream(part)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)) return;
            } catch (IOException | RuntimeException ignored) {
                return;   // no copy this time: the older one stays
            }
            part.renameTo(file);
        }, "HomeCoverSave");
        writer.setPriority(Thread.MIN_PRIORITY);
        writer.start();
    }

    private static File file(Context app, String mood) {
        return new File(app.getNoBackupFilesDir(), FILE + (mood.isEmpty() ? "" : "_" + mood) + ".jpg");
    }

    /** The day's {sunrise, sunset} for a theme with wallpaper_moods, or null for one without. */
    static void day(Context ctx, int[] sun) {
        android.content.SharedPreferences.Editor editor = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear();
        if (sun != null) editor.putInt("sunrise", sun[0]).putInt("sunset", sun[1]);
        editor.apply();
    }

    /** The time of day whose picture Home shows now; empty for a theme without them. */
    private static String mood(Context ctx) {
        android.content.SharedPreferences day = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return day.contains("sunrise") ? WallpaperMood.timeOfDay(minute(), day.getInt("sunrise", 0), day.getInt("sunset", 0)) : "";
    }

    /** morning, evening or night, by the day of the theme in use, else by the usual hours. */
    static String moodNow(Context ctx) {
        String mood = mood(ctx);
        return mood.isEmpty() ? WallpaperMood.timeOfDay(minute(), 7 * 60, 18 * 60 + 30) : mood;
    }

    private static int minute() {
        java.time.LocalTime now = java.time.LocalTime.now();
        return now.getHour() * 60 + now.getMinute();
    }

    /** Another app is in front when the time of day changes: the cover changes with it. */
    private static void followDay(Context app) {
        if (dayTimer == null) dayTimer = new Handler(Looper.getMainLooper());
        dayTimer.removeCallbacksAndMessages(null);
        android.content.SharedPreferences day = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!day.contains("sunrise")) return;
        int minutes = WallpaperMood.untilNext(minute(), day.getInt("sunrise", 0), day.getInt("sunset", 0));
        dayTimer.postDelayed(() -> {
            if (!MainActivity.inFront) load(app);
            followDay(app);
        }, minutes * 60_000L);
    }

    /** Another theme or setting: the copies are of the old look. */
    static void forget(Context ctx) {
        file(ctx, "").delete();
        for (String mood : WallpaperMood.ALL) file(ctx, mood).delete();
        homeRebuilt();
    }

    /** A theme was chosen on the TV: its own picture covers Google TV's home until Home was seen in it. Null: none. */
    static void themeChosen(Context ctx, Bitmap preview) {
        forget(ctx);
        picture = preview;
    }

    /** Home was built anew: take it, and its copy, again. */
    static void homeRebuilt() {
        savedUptime = 0;
    }

    /** Whether Home, now in front, still has to be taken: nothing taken since it was built. */
    static boolean outdated() {
        return savedUptime == 0;
    }

    /** Whether the copy is due: never saved by this process, or more than an hour ago. */
    static boolean saveDue(long saved, long now) {
        return saved == 0 || now - saved >= SAVE_EVERY_MS;
    }

    /** The helper has started: the saved copy is the picture until Home is left again. */
    static void restore(Context app) {
        if (picture != null) return;
        load(app);
        followDay(app);
    }

    /** Reads the copy for this time of day; on a first day without it, the one of another time. */
    private static void load(Context app) {
        String mood = mood(app);
        if (picture != null && mood.equals(pictureMood)) return;
        Bitmap before = picture;
        new Thread(() -> {
            try {
                Bitmap saved = BitmapFactory.decodeFile(file(app, mood).getPath());
                for (int i = 0; saved == null && before == null && i < WallpaperMood.ALL.length; i++) {
                    saved = BitmapFactory.decodeFile(file(app, WallpaperMood.ALL[i]).getPath());
                }
                if (saved == null || picture != before) return;   // none, or Home was taken meanwhile
                picture = saved;
                pictureMood = mood;
            } catch (RuntimeException | OutOfMemoryError ignored) {
                // the cover stays as it was
            }
        }, "HomeCoverLoad").start();
    }

    /** The picture's size for a window of this size: the same shape, at most MAX_WIDTH wide. */
    static int[] size(int width, int height) {
        if (width <= MAX_WIDTH) return new int[] {width, height};
        return new int[] {MAX_WIDTH, Math.max(1, Math.round(height * (MAX_WIDTH / (float) width)))};
    }
}
