package com.gathin.tvhome;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tordroid-CleanYourTV: the Home button helper. On Google TV the Home button opens Google TV's own home
 * (launcherx) whenever launcherx is enabled, and launcherx has to stay enabled for the remote's YouTube button.
 * When Google TV's home appears, this opens this launcher instead.
 *
 * It filters no keys ({@code canRequestFilterKeyEvents="false"}), so a held volume key keeps repeating and the
 * Settings button keeps working (upstream #3360), and it reads no window content. It hears only window-state,
 * content and focus events from launcherx and from this app (res/xml/home_redirect_service.xml). Other launcherx
 * windows, such as the Settings dashboard (DashboardActivity / DashboardHandler) and the profile chooser, are
 * left alone. Same behaviour as the TV Keys helper tested on a Xiaomi TV X Pro 43 (2025) (MiTV-MZTU0, Google TV 14), 28 Nov 2026.
 */
public final class HomeRedirectService extends AccessibilityService {
    static final String GOOGLE_TV_LAUNCHER = "com.google.android.apps.tv.launcherx";
    private static final long DEBOUNCE_MS = 700;

    private long lastRedirectUptime = -DEBOUNCE_MS;
    /** True while a Google TV panel other than its home (for example the Settings dashboard) is open. */
    private boolean panelOpen;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        // The XML names com.gathin.tvhome; a build under another applicationId adds its own package here.
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) return;
        List<String> names = new ArrayList<>();
        if (info.packageNames != null) names.addAll(Arrays.asList(info.packageNames));
        if (!names.contains(getPackageName())) {
            names.add(getPackageName());
            info.packageNames = names.toArray(new String[0]);
            setServiceInfo(info);
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        CharSequence cls = event.getClassName();
        int type = event.getEventType();
        int action = decide(pkg, cls == null ? "" : cls.toString(), type, getPackageName(), panelOpen);
        if (action == KEEP_PANEL_CLOSED) {
            panelOpen = false;
            return;
        }
        if (action == PANEL_OPENED) {
            panelOpen = true;
            return;
        }
        if (action != REDIRECT) return;
        panelOpen = false;
        long wait = lastRedirectUptime + DEBOUNCE_MS - SystemClock.uptimeMillis();
        if (wait > 0) {
            // Home pressed again within the guard (fast repeats): switch once when it ends, not never.
            handler.removeCallbacks(redirect);
            handler.postDelayed(redirect, wait);
            return;
        }
        redirect.run();
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable redirect = this::redirectNow;

    private void redirectNow() {
        handler.removeCallbacks(redirect);
        lastRedirectUptime = SystemClock.uptimeMillis();
        Intent home = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .setComponent(new ComponentName(this, MainActivity.class))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            startActivity(home);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // Nothing to do: Google TV's home stays.
        }
    }

    @Override
    public boolean onUnbind(Intent intent) {
        handler.removeCallbacks(redirect);
        return super.onUnbind(intent);
    }

    static final int IGNORE = 0;
    static final int REDIRECT = 1;
    static final int PANEL_OPENED = 2;
    static final int KEEP_PANEL_CLOSED = 3;

    /** What an event means, kept apart from Android so the JVM tests can read it. */
    static int decide(String pkg, String className, int type, String ownPackage, boolean panelOpen) {
        if (pkg.equals(ownPackage)) {
            return type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ? KEEP_PANEL_CLOSED : IGNORE;
        }
        if (!GOOGLE_TV_LAUNCHER.equals(pkg)) return IGNORE;
        if (type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return className.contains(".home.") ? REDIRECT : PANEL_OPENED;
        }
        // Content or focus changes: Google TV sometimes brings its home back without a window-state event, so its
        // root FrameLayout changing counts as home, but never while one of its panels is open.
        if (panelOpen) return IGNORE;
        return className.contains("FrameLayout") || className.contains(".home.") ? REDIRECT : IGNORE;
    }

    @Override
    public void onInterrupt() {
        handler.removeCallbacks(redirect);
    }

    /** True when the owner switched this helper on in Settings > Accessibility. */
    static boolean enabled(Context ctx) {
        try {
            if (Settings.Secure.getInt(ctx.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 0) != 1) return false;
            String list = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (TextUtils.isEmpty(list)) return false;
            ComponentName me = new ComponentName(ctx, HomeRedirectService.class);
            for (String s : list.split(":")) {
                ComponentName c = ComponentName.unflattenFromString(s.trim());
                if (me.equals(c)) return true;
            }
        } catch (RuntimeException ignored) {
            // treated as not enabled
        }
        return false;
    }
}
