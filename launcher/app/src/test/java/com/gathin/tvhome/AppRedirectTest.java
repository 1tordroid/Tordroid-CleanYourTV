package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class AppRedirectTest {
    @Test
    public void theReleasedAppWinsOverATestBuild() {
        assertEquals("com.tordroid.droidstream.tv",
                AppRedirect.pick(Arrays.asList("com.tordroid.droidstream.tv.debug", "com.tordroid.droidstream.tv")));
        assertEquals("com.tordroid.droidstream.tv.debug",
                AppRedirect.pick(Collections.singletonList("com.tordroid.droidstream.tv.debug")));
        assertNull(AppRedirect.pick(Collections.<String>emptyList()));
    }

    @Test
    public void nothingIsRedirectedUnlessTheThemeSaysSo() {
        assertTrue(AppRedirect.parse("").isEmpty());
        assertTrue(AppRedirect.parse(null).isEmpty());
        assertTrue(AppRedirect.parse("not json").isEmpty());
    }
}
