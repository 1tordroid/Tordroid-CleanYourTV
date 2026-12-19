package com.tordroid.security;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import com.gathin.tvhome.BuildConfig;

import java.security.MessageDigest;

/**
 * Tordroid-CleanYourTV, both editions. Checks that the running app is our signed build.
 *
 * <p>A repackaged or re-signed copy carries a different signing certificate, so its SHA-256 will not match the one
 * baked into the release build. Such a copy does not run: every activity it starts is replaced by
 * {@link TamperBlockActivity}, every time. That screen lets the user remove the app or pick another Home, so a TV
 * with a fake copy as Home is never left without a way out.
 *
 * <p>When no release certificate is baked in ({@link BuildConfig#RELEASE_CERT_SHA256} empty: debug, CI, a plain
 * upstream build) the check does nothing. A device that will not report the app's own signer is treated as genuine:
 * "unknown" is not "tampered".
 *
 * <p>A {@link ContentProvider} is created with the app process, before any activity, in both editions, so the check
 * needs no line in the launcher's own code.
 */
public final class TamperGuard extends ContentProvider {

    private static volatile boolean genuine = true;

    /** False when the running build's signer did not match our release certificate. */
    public static boolean isGenuine() {
        return genuine;
    }

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx == null) return true;
        String expected = BuildConfig.RELEASE_CERT_SHA256;
        if (expected == null || expected.isEmpty()) return true;   // no release cert baked in: nothing to check
        try {
            genuine = signerMatches(ctx, expected);
        } catch (Exception e) {
            genuine = true;   // the signer could not be read: not proof of tampering
        }
        if (!genuine) blockEveryScreen((Application) ctx.getApplicationContext());
        return true;
    }

    private static void blockEveryScreen(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle saved) {
                if (activity instanceof TamperBlockActivity) return;
                activity.startActivity(new Intent(activity, TamperBlockActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                activity.finish();
            }

            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }

    private static boolean signerMatches(Context ctx, String expected) throws Exception {
        PackageManager pm = ctx.getPackageManager();
        String pkg = ctx.getPackageName();
        Signature[] signers;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            SigningInfo si = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo;
            if (si == null) return true;
            signers = si.hasMultipleSigners() ? si.getApkContentsSigners() : si.getSigningCertificateHistory();
        } else {
            @SuppressWarnings("deprecation")
            PackageInfo info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
            @SuppressWarnings("deprecation")
            Signature[] legacy = info.signatures;
            signers = legacy;
        }
        if (signers == null) return true;
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        for (Signature sig : signers) {
            StringBuilder hex = new StringBuilder();
            for (byte b : md.digest(sig.toByteArray())) hex.append(String.format("%02x", b & 0xff));
            if (expected.equalsIgnoreCase(hex.toString())) return true;
        }
        return false;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues v) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
