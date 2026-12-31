package com.tordroid.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HookSignsTest {

    @Test
    public void hookingCodeInMapsIsSeen() {
        assertTrue(HookSigns.mappedLine("7f1a000000-7f1a100000 r-xp 00000000 fd:00 123 /data/local/tmp/frida-agent-64.so"));
        assertTrue(HookSigns.mappedLine("7f2b000000-7f2b080000 r--p 00000000 fd:00 456 /data/adb/modules/zygisk_lsposed/lib/liblspd.so"));
        assertTrue(HookSigns.mappedLine("700000-800000 r--p 0 0 0 /system/framework/XposedBridge.jar"));
    }

    @Test
    public void ordinaryAndRootLibrariesAreNot() {
        assertFalse(HookSigns.mappedLine("7f3c000000-7f3c200000 r-xp 00000000 fd:00 789 /system/lib64/libc.so"));
        assertFalse(HookSigns.mappedLine("7f3c000000-7f3c200000 r-xp 00000000 fd:00 789 /apex/com.android.art/lib64/libart.so"));
        assertFalse(HookSigns.mappedLine("7f3c000000-7f3c200000 r-xp 0 0 0 /system/lib64/libspdif.so"));
        assertFalse(HookSigns.mappedLine("7f3c000000-7f3c200000 r-xp 0 0 0 /data/adb/magisk/busybox"));
        assertFalse(HookSigns.mappedLine(null));
    }

    @Test
    public void hookFrameworkOnTheStackIsSeen() {
        StackTraceElement[] hooked = {
                new StackTraceElement("com.gathin.tvhome.MainActivity", "onCreate", "MainActivity.java", 10),
                new StackTraceElement("org.lsposed.lspd.impl.LSPosedBridge", "callback", "x", 1),
        };
        StackTraceElement[] clean = {
                new StackTraceElement("com.gathin.tvhome.MainActivity", "onCreate", "MainActivity.java", 10),
                new StackTraceElement("android.app.Activity", "performCreate", "Activity.java", 1),
        };
        assertTrue(HookSigns.inStack(hooked));
        assertFalse(HookSigns.inStack(clean));
    }

    @Test
    public void tracerPidIsRead() {
        assertEquals(0, HookSigns.tracerPid("TracerPid:\t0"));
        assertEquals(4321, HookSigns.tracerPid("TracerPid:\t4321"));
        assertEquals(0, HookSigns.tracerPid("Name:\tcom.tordroid.cleanyourtv"));
        assertEquals(0, HookSigns.tracerPid("TracerPid:\tnope"));
    }

    @Test
    public void theChecksAnswerKnownQuestionsRight() {
        assertTrue(HookSigns.answersRight());
    }
}
