package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
    public void homeAnnouncedWithAPlainClassIsRedirected() {
        assertEquals(HomeRedirectService.REDIRECT, HomeRedirectService.decide(GTV,
                "android.widget.FrameLayout", STATE, ME, false));
        assertEquals(HomeRedirectService.PANEL_OPENED, HomeRedirectService.decide(GTV,
                "com.google.android.apps.tv.launcherx.profile.core.AccountVerificationActivity", STATE, ME, false));
    }

    @Test
    public void onlyAHomePressCountsAsTheHomeKey() {
        assertTrue(HomeRedirectService.isHomeKey("android.intent.action.CLOSE_SYSTEM_DIALOGS", "homekey"));
        assertFalse(HomeRedirectService.isHomeKey("android.intent.action.CLOSE_SYSTEM_DIALOGS", "dream"));
        assertFalse(HomeRedirectService.isHomeKey("android.intent.action.CLOSE_SYSTEM_DIALOGS", null));
        assertFalse(HomeRedirectService.isHomeKey(null, "homekey"));
    }

    @Test
    public void otherAppsAreIgnored() {
        assertEquals(HomeRedirectService.IGNORE, HomeRedirectService.decide("com.google.android.youtube.tv",
                "com.google.android.apps.youtube.tv.activity.MainActivity", STATE, ME, false));
    }

    @Test
    public void theCoverStaysWhileHomePressesKeepComing() {
        assertFalse(HomeRedirectService.coverDone(true, 1000, 100, 400, false));   // Home in front, but a press just came
        assertFalse(HomeRedirectService.coverDone(true, 50, 1000, 400, false));    // Home only just back
        assertFalse(HomeRedirectService.coverDone(false, 1000, 1000, 400, false)); // Google TV's home still in front
        assertTrue(HomeRedirectService.coverDone(true, 500, 400, 400, false));
        assertTrue(HomeRedirectService.coverDone(false, 0, 1500, 400, false));     // never left on screen for good
    }

    @Test
    public void theCoverWaitsForGoogleHomeThatIsStillStarting() {
        assertFalse(HomeRedirectService.coverDone(true, 1000, 1000, 400, true));
        assertTrue(HomeRedirectService.coverDone(true, 1000, 2500, 400, true));
    }

    @Test
    public void afterABurstTheCoverStaysLonger() {
        assertFalse(HomeRedirectService.coverDone(true, 1000, 600, 1200, false));
        assertTrue(HomeRedirectService.coverDone(true, 1000, 1200, 1200, false));
    }

    @Test
    public void theCoverWaitsForAHomeThatHasToStart() {
        org.junit.Assert.assertFalse(HomeRedirectService.coldCoverDone(false, -1, 0, 2500));
        org.junit.Assert.assertFalse(HomeRedirectService.coldCoverDone(true, -1, 1600, 4000));
        org.junit.Assert.assertTrue(HomeRedirectService.coldCoverDone(true, 250, 1600, 4000));
        org.junit.Assert.assertTrue(HomeRedirectService.coldCoverDone(false, -1, 0, 7000));
    }
}
