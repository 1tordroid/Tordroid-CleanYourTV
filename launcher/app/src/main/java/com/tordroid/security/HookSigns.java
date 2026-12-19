package com.tordroid.security;

import java.util.Locale;

/**
 * Pure checks on what the process can read about itself: no Android calls, so plain JVM tests cover them.
 * They look for foreign code inside this app's own process (a hooking framework or an instrumentation agent).
 * A rooted phone, Magisk, Zygisk or an installed LSPosed that does not touch this app matches nothing here.
 */
final class HookSigns {

    /** Library or file names that only show up in /proc/self/maps when that code is loaded into this process. */
    private static final String[] MAPPED = {
            "frida", "libgadget", "xposedbridge", "liblspd", "/lspd/", "lsposed", "edxposed", "libsubstrate", "libriru_edxp",
    };

    /** Class name parts of hooking frameworks that appear in a stack trace when they sit on the call path. */
    private static final String[] STACK = {
            "de.robv.android.xposed", "org.lsposed", "lsphooker", "edxposed", "com.saurik.substrate",
    };

    private HookSigns() { }

    static boolean mappedLine(String line) {
        if (line == null) return false;
        String l = line.toLowerCase(Locale.ROOT);
        for (String s : MAPPED) if (l.contains(s)) return true;
        return false;
    }

    static boolean inStack(StackTraceElement[] stack) {
        if (stack == null) return false;
        for (StackTraceElement e : stack) {
            String c = e.getClassName().toLowerCase(Locale.ROOT);
            for (String s : STACK) if (c.contains(s)) return true;
        }
        return false;
    }

    /** The TracerPid value from a /proc/self/status line, or 0 when the line is something else. */
    static int tracerPid(String statusLine) {
        if (statusLine == null || !statusLine.startsWith("TracerPid:")) return 0;
        try {
            return Integer.parseInt(statusLine.substring("TracerPid:".length()).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
