package com.tordroid.autoupdate;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.os.Build;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

/**
 * Auto edition only. Once a day at most: read the fork's newest GitHub release, and if its update.json names a
 * higher versionCode, download the Auto APK it names (only from this fork's release downloads), check its SHA-256
 * and install it over this app. Android itself refuses an APK signed with any other key. Any failure just waits
 * for the next day; nothing here can stop Home.
 */
public final class Updater {

    static final String TAG = "TordroidAutoUpdate";
    static final String RELEASES = "https://api.github.com/repos/1tordroid/Tordroid-CleanYourTV/releases?per_page=5";
    /** The only place an update may come from. */
    static final String DOWNLOADS = "https://github.com/1tordroid/Tordroid-CleanYourTV/releases/download/";
    static final long RETRY_MS = 30L * 60 * 1000;
    static final long DAY_MS = 20L * 60 * 60 * 1000;   // a little under a day, so a daily habit still checks daily
    /** After Skip the same version is offered again after three days. */
    static final long SKIP_MS = 3L * 24 * 60 * 60 * 1000;
    static final int MAX_APK = 8 * 1024 * 1024;
    static final int MAX_JSON = 512 * 1024;

    private static volatile boolean running;

    private Updater() { }

    static void maybeCheck(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("auto_update", Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long last = prefs.getLong("last_check", 0);
        if (running || (now >= last && now - last < DAY_MS)) return;   // a clock set backwards checks again
        running = true;
        prefs.edit().putLong("last_check", now).apply();
        new Thread(() -> {
            try {
                check(context);
                prefs.edit().remove("fails").apply();
            } catch (Exception e) {
                Log.w(TAG, "update check failed: " + e);
                // Often just the network not up yet after a restart: try again soon, not tomorrow.
                int fails = prefs.getInt("fails", 0) + 1;
                prefs.edit().putInt("fails", fails).putLong("last_check", now - DAY_MS + retryAfter(fails)).apply();
            } finally {
                running = false;
            }
        }, "auto-update").start();
    }

    /**
     * Pure, unit-tested: half an hour after the first failure in a row, then one hour, then two. No longer: a check
     * that only ever falls into the first seconds after a restart would never find the network up.
     */
    static long retryAfter(int fails) {
        return RETRY_MS << Math.max(0, Math.min(fails - 1, 2));
    }

    private static void check(Context context) throws Exception {
        String releases = new String(get(RELEASES, MAX_JSON), "UTF-8");
        String infoUrl = updateJsonUrl(new JSONArray(releases));
        if (infoUrl == null) return;
        JSONObject info = new JSONObject(new String(get(infoUrl, MAX_JSON), "UTF-8"));
        long newest = info.getLong("versionCode");
        String apk = info.getString("apk");
        String sha = info.getString("sha256");
        PackageInfo me = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
        @SuppressWarnings("deprecation")
        long current = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? me.getLongVersionCode() : me.versionCode;
        if (!shouldInstall(current, newest, apk, sha)) return;
        SharedPreferences prefs = context.getSharedPreferences("auto_update", Context.MODE_PRIVATE);
        if (skipped(newest, prefs.getLong("skip_code", 0), prefs.getLong("skip_at", 0), System.currentTimeMillis())) return;
        byte[] bytes = get(apk, MAX_APK);
        if (!sha.equalsIgnoreCase(sha256(bytes))) {
            Log.w(TAG, "downloaded APK does not match update.json, not installed");
            return;
        }
        prefs.edit().putLong("offered_code", newest).putString("offered_name", info.optString("versionName")).apply();
        install(context, bytes);
    }

    /** Pure check, unit-tested: was this version skipped less than three days ago? A clock set backwards offers it again. */
    static boolean skipped(long code, long skippedCode, long skippedAt, long now) {
        return code == skippedCode && now >= skippedAt && now - skippedAt < SKIP_MS;
    }

    /** The person said no, on UpdateActivity or to Android's own question. */
    static void skip(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("auto_update", Context.MODE_PRIVATE);
        long code = prefs.getLong("offered_code", 0), now = System.currentTimeMillis();
        // Android may report the unanswered question as aborted days later: the three days do not start again.
        if (skipped(code, prefs.getLong("skip_code", 0), prefs.getLong("skip_at", 0), now)) return;
        prefs.edit().putLong("skip_code", code).putLong("skip_at", now).apply();
    }

    /** The newest non-draft release's update.json download URL, or null. */
    private static String updateJsonUrl(JSONArray releases) throws Exception {
        for (int i = 0; i < releases.length(); i++) {
            JSONObject release = releases.getJSONObject(i);
            if (release.optBoolean("draft")) continue;
            JSONArray assets = release.getJSONArray("assets");
            for (int j = 0; j < assets.length(); j++) {
                JSONObject asset = assets.getJSONObject(j);
                if ("update.json".equals(asset.optString("name"))) {
                    String url = asset.optString("browser_download_url");
                    return allowedUrl(url) ? url : null;
                }
            }
            return null;   // only the newest release counts
        }
        return null;
    }

    /** Pure check, unit-tested: a strictly newer build, from this fork's downloads, with a SHA-256 to match. */
    static boolean shouldInstall(long current, long newest, String apkUrl, String sha256) {
        return newest > current && allowedUrl(apkUrl) && apkUrl.endsWith(".apk")
                && sha256 != null && sha256.matches("(?i)[0-9a-f]{64}");
    }

    static boolean allowedUrl(String url) {
        return url != null && url.startsWith(DOWNLOADS) && !url.contains("..") && !url.contains("@");
    }

    /** A film poster for Continue watching: https only, no sign-in data, no larger than max. */
    static byte[] poster(String url, int max) throws IOException {
        if (!url.startsWith("https://") || url.contains("@")) throw new IOException("not a plain https address");
        return get(url, max);
    }

    private static byte[] get(String url, int max) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15_000);
        c.setReadTimeout(30_000);
        c.setRequestProperty("User-Agent", "Tordroid-CleanYourTV");
        c.setRequestProperty("Accept", "application/vnd.github+json, application/octet-stream, */*");
        try {
            // Release downloads redirect to GitHub's file host; HttpURLConnection follows https-to-https redirects.
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode() + " for " + url);
            if (!c.getURL().getProtocol().equals("https")) throw new IOException("not https: " + c.getURL());
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[16 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    if (out.size() > max) throw new IOException("too large: " + url);
                }
                return out.toByteArray();
            }
        } finally {
            c.disconnect();
        }
    }

    static String sha256(byte[] bytes) throws Exception {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) hex.append(String.format("%02x", b));
        return hex.toString();
    }

    private static void install(Context context, byte[] apk) throws IOException {
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(context.getPackageName());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        }
        int id = installer.createSession(params);
        try (PackageInstaller.Session session = installer.openSession(id)) {
            try (OutputStream out = session.openWrite("update.apk", 0, apk.length)) {
                out.write(apk);
                session.fsync(out);
            }
            Intent result = new Intent(context, InstallResult.class);
            // Mutable: the installer adds the status extras. Explicit, so nothing else can receive it.
            PendingIntent pi = PendingIntent.getBroadcast(context, id, result,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
            session.commit(pi.getIntentSender());
        }
    }
}
