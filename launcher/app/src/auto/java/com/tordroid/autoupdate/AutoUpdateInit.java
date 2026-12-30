package com.tordroid.autoupdate;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

/**
 * Auto edition only. A provider is created with the app process, before any activity, so it can hook the
 * activity lifecycle without a line in the launcher's own code. Each time Home comes to the front it asks
 * {@link Updater} to check (at most once a day), and it shows {@link UpdateActivity} when Android wants to ask
 * before an update: that question can only be started from an activity in front.
 */
public final class AutoUpdateInit extends ContentProvider {

    /** The install prompt waiting for an activity in front (first update after a sideload), or null. */
    static volatile Intent pendingPrompt;
    /** The activity in front right now, or null. */
    static volatile Activity front;

    @Override
    public boolean onCreate() {
        com.gathin.tvhome.FilmRow.net = Updater::poster;
        Application app = (Application) getContext().getApplicationContext();
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                front = activity;
                if (showPendingPrompt(activity)) return;
                Updater.maybeCheck(activity.getApplicationContext());
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (front == activity) front = null;
            }

            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
        return true;
    }

    static boolean showPendingPrompt(Activity activity) {
        if (pendingPrompt == null || activity == null || activity instanceof UpdateActivity) return false;
        if (activity.getSystemService(android.media.AudioManager.class).isMusicActive()) return false;   // next time Home comes up
        activity.startActivity(new Intent(activity, UpdateActivity.class));
        return true;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
