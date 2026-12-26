package com.gathin.tvhome;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * Tordroid-CleanYourTV: closes apps for the rocket on Android 14 and newer, where only the TV's own "Force stop" can.
 * The owner chose the apps; the Home button helper opens each one's App info page under the picture of Home and
 * presses Force stop and OK there. It looks at the TV's settings app only, and only while it is closing.
 */
final class AppCloser {
    private static final String TAG = "AppCloser";
    private static final long LOOK_EVERY_MS = 120;
    /** A page that never shows the button: leave that app and go on. */
    private static final long APP_LIMIT_MS = 8000;
    private static final int FIND = 0, CONFIRM = 1;

    interface Done {
        void closed(List<String> packages);
    }

    private final AccessibilityService service;
    private final Deque<String> waiting;
    private final Done done;
    private final List<String> closed = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String pkg, settings;
    private List<String> stopTexts, okTexts;
    private String[] usual;
    private int step;
    private long startedUptime;

    AppCloser(AccessibilityService service, List<String> packages, Done done) {
        this.service = service;
        this.waiting = new ArrayDeque<>(packages);
        this.done = done;
    }

    void start() {
        listenToSettings(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) service.setCacheEnabled(false);   // no events are asked for
        next();
    }

    /** Android follows the window of an app only for a helper that listens to it: else the root stays that of Home. */
    private void listenToSettings(boolean on) {
        AccessibilityServiceInfo info = service.getServiceInfo();
        if (info == null) return;
        if (on) {
            usual = info.packageNames;
            Intent page = SystemSettings.appInfo(service, service.getPackageName());
            ResolveInfo found = page == null ? null : service.getPackageManager().resolveActivity(page, PackageManager.MATCH_DEFAULT_ONLY);
            if (usual == null || found == null) return;
            info.packageNames = Arrays.copyOf(usual, usual.length + 1);
            info.packageNames[usual.length] = found.activityInfo.packageName;
        } else {
            info.packageNames = usual;
        }
        service.setServiceInfo(info);
    }

    private void next() {
        pkg = waiting.poll();
        Intent info = pkg == null ? null : SystemSettings.appInfo(service, pkg);
        if (pkg != null && info == null) {
            next();
            return;
        }
        if (pkg == null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) service.setCacheEnabled(true);
            listenToSettings(false);
            done.closed(closed);
            return;
        }
        readTexts(info);
        step = FIND;
        startedUptime = SystemClock.uptimeMillis();
        try {
            service.startActivity(info.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK
                    | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        } catch (RuntimeException e) {
            next();
            return;
        }
        handler.postDelayed(look, LOOK_EVERY_MS);
    }

    /** The two buttons as the TV's settings app writes them, in the TV's language. */
    private void readTexts(Intent info) {
        stopTexts = new ArrayList<>();
        okTexts = new ArrayList<>();
        PackageManager pm = service.getPackageManager();
        ResolveInfo page = pm.resolveActivity(info, PackageManager.MATCH_DEFAULT_ONLY);
        settings = page == null ? "" : page.activityInfo.packageName;
        try {
            Resources res = pm.getResourcesForApplication(settings);
            for (String name : new String[] {"device_apps_app_management_force_stop", "force_stop"}) add(stopTexts, res, name);
            for (String name : new String[] {"settings_ok", "ok"}) add(okTexts, res, name);
        } catch (PackageManager.NameNotFoundException ignored) {
            // the English words below
        }
        stopTexts.add("Force stop");
        okTexts.add(service.getString(android.R.string.ok));
        okTexts.add("OK");
    }

    private void add(List<String> texts, Resources res, String name) {
        int id = res.getIdentifier(name, "string", settings);
        if (id != 0) texts.add(res.getString(id));
    }

    private final Runnable look = new Runnable() {
        @Override
        public void run() {
            if (SystemClock.uptimeMillis() - startedUptime > APP_LIMIT_MS) {
                next();
                return;
            }
            AccessibilityNodeInfo root = service.getRootInActiveWindow();
            trace(root);
            // Another window is in front (the owner pressed something): nothing is read or pressed there.
            if (root != null && settings.contentEquals(String.valueOf(root.getPackageName()))) {
                if (step == FIND) {
                    AccessibilityNodeInfo stop = button(root, stopTexts);
                    if (stop != null && !stop.isEnabled()) {
                        closed.add(pkg);   // greyed out: it is not running
                        next();
                        return;
                    }
                    if (stop != null && stop.performAction(AccessibilityNodeInfo.ACTION_CLICK)) step = CONFIRM;
                } else {
                    AccessibilityNodeInfo ok = button(root, okTexts);
                    if (ok != null && ok.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                        closed.add(pkg);
                        handler.postDelayed(AppCloser.this::next, 350);
                        return;
                    }
                }
            }
            handler.postDelayed(this, LOOK_EVERY_MS);
        }
    };

    /** Silent unless asked for on the TV: setprop log.tag.AppCloser DEBUG. */
    private void trace(AccessibilityNodeInfo root) {
        if (!Log.isLoggable(TAG, Log.DEBUG)) return;
        StringBuilder seen = new StringBuilder();
        list(root, seen, 0);
        Log.d(TAG, pkg + " step " + step + " root " + (root == null ? "none" : root.getPackageName()) + " wants " + settings
                + " " + (step == FIND ? stopTexts : okTexts) + ":" + seen);
    }

    private static void list(AccessibilityNodeInfo node, StringBuilder out, int depth) {
        if (node == null || depth > 25 || out.length() > 1500) return;
        if (node.getText() != null) out.append(" [").append(node.getText()).append(node.isClickable() ? " c" : "").append(node.isEnabled() ? "" : " off").append(']');
        for (int i = 0; i < node.getChildCount(); i++) list(node.getChild(i), out, depth + 1);
    }

    /** The pressable row or button that carries exactly one of these texts. */
    private static AccessibilityNodeInfo button(AccessibilityNodeInfo root, List<String> texts) {
        for (String text : texts) {
            for (AccessibilityNodeInfo node : root.findAccessibilityNodeInfosByText(text)) {
                if (!same(node.getText(), text)) continue;
                AccessibilityNodeInfo at = node;
                while (at != null && !at.isClickable()) at = at.getParent();
                if (at != null) return at;
            }
        }
        return null;
    }

    static boolean same(CharSequence shown, String wanted) {
        return shown != null && shown.toString().trim().equalsIgnoreCase(wanted.trim());
    }
}
