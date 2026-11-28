package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import android.view.accessibility.AccessibilityEvent;

import org.junit.Test;

public class HomeRedirectServiceTest {
    private static final String ME = "com.gathin.tvhome";
    private static final String GTV = HomeRedirectService.GOOGLE_TV_LAUNCHER;
    private static final int STATE = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
    private static final int CONTENT = AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;

    @Test
    public void googleTvHomeIsRedirected() {
        assertEquals(HomeRedirectService.REDIRECT, HomeRedirectService.decide(GTV,
                "com.google.android.apps.tv.launcherx.home.HomeActivity", STATE, ME, false));
    }

    @Test
    public void theSettingsDashboardIsLeftAlone() {
        assertEquals(HomeRedirectService.PANEL_OPENED, HomeRedirectService.decide(GTV,
                "com.google.android.apps.tv.launcherx.dashboard.DashboardActivity", STATE, ME, false));
        // While it is open, its own FrameLayout changing is not Google TV's home coming back.
        assertEquals(HomeRedirectService.IGNORE, HomeRedirectService.decide(GTV,
                "android.widget.FrameLayout", CONTENT, ME, true));
    }

    @Test
    public void homeComingBackWithoutAStateEventIsRedirected() {
        assertEquals(HomeRedirectService.REDIRECT, HomeRedirectService.decide(GTV,
                "android.widget.FrameLayout", CONTENT, ME, false));
        assertEquals(HomeRedirectService.IGNORE, HomeRedirectService.decide(GTV,
                "android.widget.TextView", CONTENT, ME, false));
    }

    @Test
    public void ourOwnWindowClosesAnyPanel() {
        assertEquals(HomeRedirectService.KEEP_PANEL_CLOSED, HomeRedirectService.decide(ME,
                "com.gathin.tvhome.MainActivity", STATE, ME, true));
        assertEquals(HomeRedirectService.IGNORE, HomeRedirectService.decide(ME,
                "android.widget.FrameLayout", CONTENT, ME, true));
    }

    @Test
    public void otherAppsAreIgnored() {
        assertEquals(HomeRedirectService.IGNORE, HomeRedirectService.decide("com.google.android.youtube.tv",
                "com.google.android.apps.youtube.tv.activity.MainActivity", STATE, ME, false));
    }
}
