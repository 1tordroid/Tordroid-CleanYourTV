package com.gathin.tvhome;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Tordroid-CleanYourTV: the Home button helper. On Google TV the Home button opens Google TV's own home
 * (launcherx) whenever launcherx is enabled, and launcherx has to stay enabled for the remote's YouTube button.
 * This opens this launcher instead, at the earliest moment an app is told about the press: Android announces a
 * Home press to running apps (ACTION_CLOSE_SYSTEM_DIALOGS, reason "homekey") on its way to starting Google TV's
 * home, well before that home has drawn, so this launcher is usually back in front before it shows. Google TV's
 * home. Android still starts Google TV's home first and only then lets this launcher take over, so from the press
 * until this launcher is in front a picture of Home (HomeCover) lies over the screen. Google TV's
 * home appearing by any other road (after leaving an app, after a restart) is still caught by its window events.
 *
 * It filters no keys ({@code canRequestFilterKeyEvents="false"}), so a held volume key keeps repeating and the
 * Settings button keeps working (upstream #3360), and it reads window content only
 * for AppCloser, while the rocket closes apps. It hears only window-state,
 * content and focus events from launcherx, from this app (res/xml/home_redirect_service.xml) and from the apps whose
 * remote button the owner gave a new job (RemoteButtons). Other launcherx
 * windows, such as the Settings dashboard (DashboardActivity / DashboardHandler) and the profile chooser, are
 * left alone. Same behaviour as the TV Keys helper tested on a Xiaomi TV X Pro 43 (2025) (MiTV-MZTU0, Google TV 14), 28 Nov 2026.
 */
public final class HomeRedirectService extends AccessibilityService {
    static final String GOOGLE_TV_LAUNCHER = "com.google.android.apps.tv.launcherx";
    private static final String TAG = "HomeRedirect";
    private static final long DEBOUNCE_MS = 700;
    /** A Google TV home window this soon after a Home press belongs to that press, not to a second one. */
    private static final long HOME_KEY_WINDOW_MS = 1500;
    /**
     * The cover goes once Home has been in front this long (the switch animation under it is over) and no Home press came for
     * COVER_QUIET_MS (each press in a burst starts Google TV's home again), or at the limit after the last press.
     */
    private static final long COVER_AFTER_HOME_MS = 500;
    private static final long COVER_QUIET_MS = 400;
    private static final long COVER_QUIET_BURST_MS = 1200;
    private static final long COVER_LIMIT_MS = 1500;
    private static final long COVER_AWAIT_LIMIT_MS = 2500;
    private static final long COVER_CHECK_MS = 50;
    /** A Home that has to start from nothing: about 3 s on a MiTV-MZTU0, its first onResume alone 1.1 s. */
    private static final long COVER_COLD_LIMIT_MS = 7000;
    private static final long COVER_AFTER_DRAWN_MS = 250;
    /** Should Android never tell that Home is drawn. */
    private static final long COVER_AFTER_COLD_HOME_MS = 4000;
    private static final String REASON = "reason";
    private static final String REASON_HOME_KEY = "homekey";

    private long lastRedirectUptime = -DEBOUNCE_MS;
    /** True while a Google TV panel other than its home (for example the Settings dashboard) is open. */
    private boolean panelOpen;
    private long homeKeyUptime = -HOME_KEY_WINDOW_MS;
    /** True from a Home press until Google TV's home window for it was seen, or the window above ran out. */
    private boolean homeKeyPending;
    private boolean receiverRegistered;
    /** The running helper, for Home to say it is back in front. */
    private static volatile HomeRedirectService running;
    private View cover;
    private long coverUptime;
    private long coverQuietMs = COVER_QUIET_MS;
    private boolean awaitGoogleHome;
    /** The cover went up before Home was ever in front in this process. */
    private boolean coldHome;
    /** The rocket is closing apps: the cover stays until it is done. */
    private boolean closing;
    private long googleHomeUptime = -HOME_KEY_WINDOW_MS;
    private static volatile long homeFrontUptime;
    private static volatile long homeDrawnUptime;

    /** Main thread, like the accessibility events. */
    private final BroadcastReceiver homeKeyReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !isHomeKey(intent.getAction(), intent.getStringExtra(REASON))) return;
            homeKeyPending = true;
            long pressed = SystemClock.uptimeMillis();
            // A burst leaves Google TV's home starting several times over: the last one can come late.
            coverQuietMs = pressed - homeKeyUptime < HOME_KEY_WINDOW_MS ? COVER_QUIET_BURST_MS : COVER_QUIET_MS;
            homeKeyUptime = pressed;
            panelOpen = false;               // Home closes Google TV's panels as well
            // On Home itself the last picture is stale (another tile may be focused now): take a new one first.
            // From another app Google TV's home may still be starting (a second or two when it was not running)
            // and comes to the front when it is ready, after this launcher: the cover waits for that.
            awaitGoogleHome = !MainActivity.inFront
                    && SystemClock.uptimeMillis() - googleHomeUptime > HOME_KEY_WINDOW_MS;
            if (MainActivity.inFront) {
                HomeCover.captureFront(showCover);
                handler.postDelayed(showCover, COVER_CHECK_MS);   // the copy can fail while Home is leaving
            } else {
                showCover.run();
            }
            redirectNow();
        }
    };

    @Override
    // The flag exists from Android 13; below it the two-argument call is the only one.
    @android.annotation.SuppressLint("UnspecifiedRegisterReceiverFlag")
    protected void onServiceConnected() {
        super.onServiceConnected();
        running = this;
        TileWarm.begin(this);
        HomeCover.restore(getApplicationContext());
        googleHomeLooks = 0;
        handler.postDelayed(leaveGoogleHome, 150);   // a moment for the saved picture
        // Before the early return below: the Home press must be heard whatever the service info says.
        if (!receiverRegistered) {
            IntentFilter closing = new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(homeKeyReceiver, closing, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(homeKeyReceiver, closing);
            }
            receiverRegistered = true;
        }
        getSharedPreferences(Config.PERSONAL_LINE_PREFS, MODE_PRIVATE).edit().putBoolean(WAS_ON, true).apply();
        ServiceRepair.connected(this, getClass());
        listen();
    }

    /** Set once the helper ran: Home may say later that it is off (MainActivity.showRedirectCardIfNeeded). */
    static final String WAS_ON = "home_helper_was_on";
    private final RemoteButtons buttons = new RemoteButtons();

    /** Google TV's home, this app (under whichever applicationId it was built) and the apps of the remote buttons. */
    private void listen() {
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) return;
        Set<String> names = new LinkedHashSet<>(Arrays.asList(GOOGLE_TV_LAUNCHER, "com.gathin.tvhome", getPackageName()));
        names.addAll(RemoteButtons.watched(this));
        info.packageNames = names.toArray(new String[0]);
        setServiceInfo(info);
    }

    /** The remote buttons were changed. While the rocket closes apps the list belongs to it: its end asks again. */
    static void listenAgain() {
        HomeRedirectService service = running;
        if (service != null && !service.closing) service.listen();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        CharSequence cls = event.getClassName();
        int type = event.getEventType();
        if (pkg.equals(getPackageName())) buttons.homeInFront();
        else if (!closing && type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && buttons.cameToFront(this, pkg, SystemClock.uptimeMillis())) return;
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
        awaitGoogleHome = false;
        googleHomeUptime = SystemClock.uptimeMillis();
        // From another app the Home signal reaches a background process half a second late (Android holds it):
        // Google TV's home announcing itself is then the first news of the press.
        if (!MainActivity.inFront) showCover.run();
        long now = SystemClock.uptimeMillis();
        if (homeKeyPending) {
            // Google TV's home for the press that was already answered: no guard, and nothing to do when this
            // launcher is in front again by now.
            homeKeyPending = false;
            if (now - homeKeyUptime <= HOME_KEY_WINDOW_MS) {
                if (!MainActivity.inFront) redirectNow();
                return;
            }
        }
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
    /** The late switch after fast repeated presses: not when this launcher is in front already (it would only
     *  send Home's focus back to the first tile). */
    private final Runnable redirect = () -> {
        if (!MainActivity.inFront) redirectNow();
    };

    /**
     * Android had ended this process and Home was pressed before the helper was back: Google TV's home is in front and
     * may say nothing for a long time (12 s on a MiTV-MZTU0). An app reads only its own tasks and the home ones here,
     * so another app in front is never seen, and never left.
     */
    private int googleHomeLooks;
    private final Runnable leaveGoogleHome = () -> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || MainActivity.inFront) return;
        try {
            for (android.app.ActivityManager.RunningTaskInfo task
                    : getSystemService(android.app.ActivityManager.class).getRunningTasks(5)) {
                if (task.topActivity == null || !task.isVisible()) continue;
                if (decide(task.topActivity.getPackageName(), task.topActivity.getClassName(),
                        AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, getPackageName(), false) != REDIRECT) continue;
                showCover();
                redirectNow();
                return;
            }
        } catch (RuntimeException ignored) {
            return;   // not told: its next window event brings this launcher, as before
        }
        // After an update Google's Home can come to the front a little later than this helper.
        if (++googleHomeLooks < 6) handler.postDelayed(this.leaveGoogleHome, 1000);
    };

    /** The rocket closes these apps through the TV's Force stop, under the picture of Home. False: the helper is off. */
    static boolean close(java.util.List<String> packages, AppCloser.Done done) {
        HomeRedirectService service = running;
        if (service == null || service.closing) return false;
        service.closing = true;
        service.showCover();
        new AppCloser(service, packages, closed -> {
            service.closing = false;
            service.listen();
            service.redirectNow();
            done.closed(closed);
        }).start();
        return true;
    }

    /** Another theme was chosen: its picture (HomeCover) stays in front until Home is built in it. */
    static void coverForTheme() {
        HomeRedirectService service = running;
        if (service != null) service.showCover();
    }

    private void redirectNow() {
        handler.removeCallbacks(redirect);
        lastRedirectUptime = SystemClock.uptimeMillis();
        Intent home = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .setComponent(new ComponentName(this, MainActivity.class))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        try {
            startActivity(home);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // Nothing to do: Google TV's home stays.
        }
    }

    @Override
    public boolean onUnbind(Intent intent) {
        ServiceRepair.disconnected(this, getClass());   // switched off by the owner; a force stop never gets here
        handler.removeCallbacks(redirect);
        stopListening();
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(redirect);
        stopListening();
        super.onDestroy();
    }

    /** A picture of Home over everything, until Home is back or the limit runs out. One at a time. */
    private final Runnable showCover = this::showCover;

    private void showCover() {
        Bitmap picture = HomeCover.picture();
        // No picture yet (the very first start): from another app plain black, rather than Google TV's home.
        if (picture == null && MainActivity.inFront) return;
        coverUptime = SystemClock.uptimeMillis();
        if (homeFrontUptime == 0) coldHome = true;
        handler.removeCallbacks(dropCover);
        if (cover == null) {
            try {
                ImageView view = new ImageView(this);
                view.setScaleType(ImageView.ScaleType.FIT_XY);
                view.setBackgroundColor(Color.BLACK);
                WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                        PixelFormat.OPAQUE);
                lp.windowAnimations = 0;
                getSystemService(WindowManager.class).addView(view, lp);
                cover = view;
                view.setImageBitmap(picture);
            } catch (RuntimeException ignored) {
                cover = null;                // no cover: the switch itself still happens
            }
        } else if (cover instanceof ImageView) {
            ((ImageView) cover).setImageBitmap(picture);
        }
        handler.postDelayed(dropCover, COVER_CHECK_MS);
    }

    private final Runnable dropCover = new Runnable() {
        @Override
        public void run() {
            long now = SystemClock.uptimeMillis();
            if (closing) {
                coverUptime = now;
                handler.postDelayed(this, COVER_CHECK_MS);
                return;
            }
            if (coldHome) {
                if (coldCoverDone(MainActivity.inFront, homeDrawnUptime == 0 ? -1 : now - homeDrawnUptime,
                        now - homeFrontUptime, now - coverUptime)) removeCover();
                else handler.postDelayed(this, COVER_CHECK_MS);
                return;
            }
            if (coverDone(MainActivity.inFront, now - homeFrontUptime, now - coverUptime, coverQuietMs,
                    awaitGoogleHome)) {
                removeCover();
            }
            else {
                handler.postDelayed(this, COVER_CHECK_MS);
            }
        }
    };

    /**
     * The same while Home itself still has to start (Android had ended the process to free memory): the cover waits
     * for it, or Google TV's home was seen again for half a second in between.
     */
    static boolean coldCoverDone(boolean homeInFront, long sinceDrawn, long sinceHomeFront, long sinceAsked) {
        return sinceAsked >= COVER_COLD_LIMIT_MS
                || homeInFront && (sinceDrawn >= COVER_AFTER_DRAWN_MS || sinceHomeFront >= COVER_AFTER_COLD_HOME_MS);
    }

    /** Whether the cover has done its work: Home steadily in front and the presses over, or the limit reached. */
    static boolean coverDone(boolean homeInFront, long sinceHomeFront, long sinceAsked, long quiet,
            boolean awaiting) {
        if (awaiting) return sinceAsked >= COVER_AWAIT_LIMIT_MS;
        if (sinceAsked >= COVER_LIMIT_MS) return true;
        return homeInFront && sinceHomeFront >= COVER_AFTER_HOME_MS && sinceAsked >= quiet;
    }

    private void removeCover() {
        handler.removeCallbacks(dropCover);
        handler.removeCallbacks(showCover);
        awaitGoogleHome = false;
        coldHome = false;
        View view = cover;
        cover = null;
        if (view == null) return;
        try {
            getSystemService(WindowManager.class).removeViewImmediate(view);
        } catch (RuntimeException ignored) {
            // already gone
        }
    }

    static void homeIsDrawn() {
        homeDrawnUptime = SystemClock.uptimeMillis();
    }

    /** Home is in front again (MainActivity.onResume): the cover may go once that has lasted. */
    static void homeIsBack() {
        homeFrontUptime = SystemClock.uptimeMillis();
    }

    private void stopListening() {
        removeCover();
        if (running == this) running = null;
        if (!receiverRegistered) return;
        receiverRegistered = false;
        try {
            unregisterReceiver(homeKeyReceiver);
        } catch (IllegalArgumentException ignored) {
            // already gone
        }
    }

    /** Android's announcement of a Home press, kept apart from Android for the JVM tests. */
    static boolean isHomeKey(String action, String reason) {
        return Intent.ACTION_CLOSE_SYSTEM_DIALOGS.equals(action) && REASON_HOME_KEY.equals(reason);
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
            // A window of launcherx's own that is not its home (the Settings dashboard, the profile chooser) is a
            // panel. Its home also announces itself with a plain framework class (android.widget.FrameLayout,
            // seen after leaving YouTube), which has to switch like the home it is, or Google TV's home stays.
            boolean ownClass = className.startsWith(GOOGLE_TV_LAUNCHER);
            return ownClass && !className.contains(".home.") ? PANEL_OPENED : REDIRECT;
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
