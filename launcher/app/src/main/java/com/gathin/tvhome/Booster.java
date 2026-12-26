package com.gathin.tvhome;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tordroid-CleanYourTV: the rocket in the top bar. It shows the free memory and the apps opened lately, and closes
 * them: by hand, or by itself some hours after an app was left (MainActivity.showRocketTimes). By itself only while Home is
 * in front, so nothing of it ever runs in the background.
 *
 * Android 14 lets an app end only its own background processes, so there AppCloser uses the TV's own Force stop, or,
 * with the Home button helper off, the owner does on the app's page.
 */
final class Booster {
    static final int SHOWN = 6;
    /** Per app: as the rule for all, or never. */
    static final int AS_ALL = 0, NEVER = -1;
    private static final int DEFAULT_MINUTES = 6 * 60;
    private static final String PREFS = "rocket", ALL = "all_minutes", APP = "app:", LEFT = "left:", SHUT = "closed:";
    /** The Tordroid family lets go of its own memory; ending it would only make the next start slower. */
    private static final String FAMILY = "com.tordroid.";

    private Booster() {
    }

    static boolean canClose() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE;
    }

    /** {free, total} in MB. */
    static long[] memoryMb(Context ctx) {
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        ctx.getSystemService(ActivityManager.class).getMemoryInfo(memory);
        return new long[] {memory.availMem >> 20, memory.totalMem >> 20};
    }

    /** The apps opened from Home lately and not closed with the rocket since, newest first. */
    static List<String> recent(Context ctx) {
        return recent(LastOpened.all(ctx), prefs(ctx).getAll(), ctx.getPackageName(), System.currentTimeMillis());
    }

    /** opened: package to the time it was opened. saved: this class's own notes, "closed:package" to the time. */
    static List<String> recent(Map<String, ?> opened, Map<String, ?> saved, String own, long now) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, ?> e : opened.entrySet()) {
            if (!(e.getValue() instanceof Long) || isProtected(e.getKey(), own)) continue;
            Object shut = saved.get(SHUT + e.getKey());
            // A closing time in the future was noted while the TV's clock was wrong: it says nothing.
            if (!(shut instanceof Long) || (Long) shut < (Long) e.getValue() || (Long) shut > now) out.add(e.getKey());
        }
        Collections.sort(out, (a, b) -> Long.compare((Long) opened.get(b), (Long) opened.get(a)));
        return out;
    }

    /** Never closed in any way: this Home, and Remote Mapper, whose buttons stop working once Android force-stops it. */
    static boolean isProtected(String pkg, String own) {
        return pkg.equals(own) || pkg.equals("com.tordroid.remotemapper");
    }

    static boolean family(String pkg) {
        return pkg.startsWith(FAMILY);
    }

    static void markClosed(Context ctx, List<String> packages) {
        SharedPreferences.Editor editor = prefs(ctx).edit();
        for (String pkg : packages) editor.putLong(SHUT + pkg, System.currentTimeMillis());
        editor.apply();
    }

    /** Home is back from this app: its time starts now, not when it was opened. */
    static void markLeft(Context ctx, String pkg) {
        prefs(ctx).edit().putLong(LEFT + pkg, System.currentTimeMillis()).apply();
    }

    /** Minutes after which apps are closed; 0 is Off. */
    static int allMinutes(Context ctx) {
        return prefs(ctx).getInt(ALL, DEFAULT_MINUTES);
    }

    static void setAllMinutes(Context ctx, int minutes) {
        prefs(ctx).edit().putInt(ALL, minutes).apply();
    }

    /** AS_ALL, NEVER or this app's own minutes. The family is left alone unless a time was set for it. */
    static int appMinutes(Context ctx, String pkg) {
        return prefs(ctx).getInt(APP + pkg, family(pkg) ? NEVER : AS_ALL);
    }

    static void setAppMinutes(Context ctx, String pkg, int minutes) {
        prefs(ctx).edit().putInt(APP + pkg, minutes).apply();
    }

    /** An own time in minutes: 5 minutes at least, a week at most. */
    static int ownMinutes(int hours, int minutes) {
        return Math.max(5, Math.min(7 * 24 * 60, hours * 60 + minutes));
    }

    static boolean due(long leftMillis, long now, int allMinutes, int appMinutes) {
        int minutes = appMinutes == AS_ALL ? allMinutes : appMinutes;
        return minutes > 0 && now - leftMillis >= minutes * 60_000L;
    }

    /** The apps whose time is up. */
    static List<String> dueApps(Context ctx) {
        long now = System.currentTimeMillis();
        int all = allMinutes(ctx);
        List<String> out = new ArrayList<>();
        for (String pkg : recent(ctx)) {
            long left = Math.max(LastOpened.get(ctx, pkg), prefs(ctx).getLong(LEFT + pkg, 0));
            if (due(left, now, all, appMinutes(ctx, pkg))) out.add(pkg);
        }
        return out;
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
