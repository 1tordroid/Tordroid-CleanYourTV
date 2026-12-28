package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

/** Tordroid-CleanYourTV: one card after an update says what is new. Its text is in the app: nothing is fetched. */
final class WhatsNew {
    /** The versionCode that strings whats_new_* describe; raise it together with the text. */
    static final int TEXT_FOR = 32;
    private static final String SEEN = "whats_new_seen";

    private WhatsNew() {
    }

    static boolean due(Context ctx) {
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return due(BuildConfig.VERSION_CODE, prefs(ctx).getInt(SEEN, 0), info.lastUpdateTime > info.firstInstallTime, TEXT_FOR);
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    static boolean due(int version, int seen, boolean updated, int textFor) {
        return updated && seen < version && version == textFor;
    }

    static void seen(Context ctx) {
        prefs(ctx).edit().putInt(SEEN, BuildConfig.VERSION_CODE).apply();
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(Config.PERSONAL_LINE_PREFS, Context.MODE_PRIVATE);
    }
}
