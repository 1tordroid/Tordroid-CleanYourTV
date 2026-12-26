package com.gathin.tvhome;

import android.content.pm.ApplicationInfo;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SystemSettingsTest {
    @Test
    public void uninstallIsOfferedOnlyForAppsThatAreNotPartOfTheSystem() {
        assertTrue(SystemSettings.removable(ApplicationInfo.FLAG_HAS_CODE));
        assertFalse(SystemSettings.removable(ApplicationInfo.FLAG_SYSTEM));
        assertFalse(SystemSettings.removable(ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP));
    }
}
