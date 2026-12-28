package com.gathin.tvhome;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Tordroid-CleanYourTV: a remote button that opens an app can open another one instead (hold OK on the gear > Remote
 * buttons). The Home button helper notices that the button's app came to the front and opens the chosen one. No key is
 * filtered, so a held volume key keeps repeating. Off until a button is added; the helper listens to the chosen apps only.
 */
final class RemoteButtons {
    private static final String PREFS = "remote_buttons";
    /** A target that is an action, not an app: Droid Stream's Live TV page. */
    static final String ACTION = "action:";
    static final String LIVE_TV = ACTION + "com.tordroid.droidstream.tv.OPEN_LIVE_TV";
    /** One press can bring several windows of the button's app. */
    private static final long GAP_MS = 1500;

    private long lastUptime = -GAP_MS;
    /** The app opened here last: with two buttons that point at each other, it must not be sent back. */
    private String opened;

    /** The button's app to what it opens instead. */
    static Map<String, String> all(Context ctx) {
        Map<String, String> out = new TreeMap<>();
        for (Map.Entry<String, ?> e : prefs(ctx).getAll().entrySet()) {
            if (e.getValue() instanceof String) out.put(e.getKey(), (String) e.getValue());
        }
        return out;
    }

    static Set<String> watched(Context ctx) {
        return all(ctx).keySet();
    }

    /** target null: the button does its own job again. */
    static void set(Context ctx, String from, String target) {
        SharedPreferences.Editor editor = prefs(ctx).edit();
        if (target == null) editor.remove(from);
        else editor.putString(from, target);
        editor.apply();
        HomeRedirectService.listenAgain();
    }

    /** What opens the target, or null while it is not installed. */
    static Intent intent(Context ctx, String target) {
        PackageManager pm = ctx.getPackageManager();
        if (target.startsWith(ACTION)) {
            Intent ask = new Intent(target.substring(ACTION.length())).addCategory(Intent.CATEGORY_DEFAULT);
            ResolveInfo found = null;
            for (ResolveInfo r : pm.queryIntentActivities(ask, 0)) {
                // The released app before a test build of it.
                if (found == null || found.activityInfo.packageName.endsWith(".debug")) found = r;
            }
            return found == null ? null
                    : ask.setComponent(new ComponentName(found.activityInfo.packageName, found.activityInfo.name));
        }
        Intent launch = pm.getLeanbackLaunchIntentForPackage(target);
        return launch != null ? launch : pm.getLaunchIntentForPackage(target);
    }

    /** A window of this app came to the front. True when another app was opened in its place. */
    boolean cameToFront(Context ctx, String pkg, long now) {
        String target = prefs(ctx).getString(pkg, null);
        if (target == null || !replaces(pkg, LastOpened.last, opened, now - lastUptime)) return false;
        Intent open = intent(ctx, target);
        if (open == null) return false;   // not installed any more: the button keeps its own app
        try {
            ctx.startActivity(open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            return false;
        }
        lastUptime = now;
        opened = open.getComponent() == null ? open.getPackage() : open.getComponent().getPackageName();
        return true;
    }

    /** Home is in front: the next press starts afresh. */
    void homeInFront() {
        opened = null;
    }

    /** Not for an app opened from its own tile on Home, not for the one just opened here, and once per press. */
    static boolean replaces(String pkg, String openedFromHome, String openedHere, long sinceLast) {
        return !pkg.equals(openedFromHome) && !pkg.equals(openedHere) && sinceLast >= GAP_MS;
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
