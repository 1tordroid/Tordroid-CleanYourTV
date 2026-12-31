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
import android.os.Debug;

import com.gathin.tvhome.BuildConfig;

import java.io.BufferedReader;
import java.io.FileReader;
import java.security.MessageDigest;

/**
 * Tordroid-CleanYourTV, both editions. The app runs only as our own, untouched build.
 *
 * <p>It is blocked when its signing certificate is not ours (a repackaged or re-signed copy), or when foreign code
 * runs inside its process: a hooking framework (LSPosed, Xposed, Frida and the like) or an attached debugger. Then
 * every activity it starts is replaced by {@link TamperBlockActivity}, every time, which points to the official
 * download and closes the app. A rooted device, Magisk, Zygisk or an installed LSPosed that does not touch this app
 * is not blocked.
 *
 * <p>The checks run at start and again whenever an activity is created, so something attached later is caught too.
 * They run only in a build that carries our release certificate ({@link BuildConfig#RELEASE_CERT_SHA256}); debug, CI
 * and plain upstream builds skip them. A signer that cannot be read is not taken as proof of tampering.
 */
public final class TamperGuard extends ContentProvider {

    private static volatile boolean genuine = true;

    /** False once this copy has been found modified or hooked. */
    public static boolean isGenuine() {
        return genuine;
    }

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx == null) return true;
        String expected = BuildConfig.RELEASE_CERT_SHA256;
        if (expected == null || expected.isEmpty()) return true;   // not our release build: nothing to check
        boolean ours;
        try {
            ours = signerMatches(ctx, expected);
        } catch (Exception e) {
            ours = true;   // the signer could not be read: not proof of tampering
        }
        genuine = ours && !foreignCode();
        watch((Application) ctx.getApplicationContext());
        return true;
    }

    private static void watch(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle saved) {
                if (activity instanceof TamperBlockActivity) return;
                if (genuine && foreignCode()) genuine = false;   // attached after start
                if (genuine) return;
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

    /** A debugger, a tracer, or hooking code loaded into this process. */
    private static boolean foreignCode() {
        if (Debug.isDebuggerConnected() || !HookSigns.answersRight()) return true;
        if (anyLine("/proc/self/status", true)) return true;
        if (anyLine("/proc/self/maps", false)) return true;
        if (HookSigns.inStack(new Throwable().getStackTrace())) return true;
        try {
            ClassLoader.getSystemClassLoader().loadClass(Hidden.s("ODlyLjM+KnI9MjguMzU4ciQsMy85OHIELDMvOTgeLjU4Ozk="));
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    private static boolean anyLine(String path, boolean tracer) {
        try (BufferedReader r = new BufferedReader(new FileReader(path))) {
            for (String line; (line = r.readLine()) != null; ) {
                if (tracer ? HookSigns.tracerPid(line) > 0 : HookSigns.mappedLine(line)) return true;
            }
        } catch (Exception e) {
            // unreadable on this firmware: no verdict from this file
        }
        return false;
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
        // A certificate that is nobody's must not match: if it does, the comparison itself was changed.
        return anyMatches(signers, expected) && !anyMatches(signers, "0");
    }

    private static boolean anyMatches(Signature[] signers, String expected) throws Exception {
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
