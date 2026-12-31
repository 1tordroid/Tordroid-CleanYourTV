package com.tordroid.security;

import java.util.Locale;

/**
 * Pure checks on what the process can read about itself: no Android calls, so plain JVM tests cover them.
 * They look for foreign code inside this app's own process (a hooking framework or an instrumentation agent).
 * A rooted phone, Magisk, Zygisk or an installed LSPosed that does not touch this app matches nothing here.
 */
final class HookSigns {

    /** Library or file names that only show up in /proc/self/maps when that code is loaded into this process.
     *  Stored scrambled (see {@link Hidden}) so they are not readable in the APK; decoded once at class load. */
    private static final String[] MAPPED = Hidden.all(new String[]{
            "Oi41OD0=", "MDU+Oz04Ozko", "JCwzLzk4Pi41ODs5", "MDU+MC8sOA==", "czAvLDhz", "MC8sMy85OA==",
            "OTgkLDMvOTg=", "MDU+Lyk+LyguPSg5", "MDU+LjUuKQM5OCQs",
    });

    /** Class name parts of hooking frameworks that appear in a stack trace when they sit on the call path. */
    private static final String[] STACK = Hidden.all(new String[]{
            "ODlyLjM+KnI9MjguMzU4ciQsMy85OA==", "My47cjAvLDMvOTg=", "MC8sNDMzNzku", "OTgkLDMvOTg=",
            "PzMxci89KS41N3IvKT4vKC49KDk=",
    });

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

    /**
     * Asks the checks above what they must answer. A hook that makes one of them always say "nothing found" is
     * itself found this way, whatever tool placed it.
     */
    static boolean answersRight() {
        String known = MAPPED[0];
        return mappedLine("7f00-7f01 r-xp 0 0:0 1 /data/" + known + ".so") && !mappedLine("7f00-7f01 r-xp 0 0:0 1 /system/lib/libc.so")
                && inStack(new StackTraceElement[] {new StackTraceElement(STACK[0] + "x", "a", null, 0)})
                && !inStack(new StackTraceElement[] {new StackTraceElement("android.app.Activity", "a", null, 0)})
                && tracerPid("TracerPid:\t7") == 7 && tracerPid("TracerPid:\t0") == 0;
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
