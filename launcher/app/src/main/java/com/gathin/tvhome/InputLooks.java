package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Tordroid-CleanYourTV: an own name for an input, and inputs kept behind "More inputs" (hold OK on one in the Inputs
 * list). Only this launcher's list changes; the TV's own input settings are left as they are.
 */
final class InputLooks {
    private static final String PREFS = "input_looks", NAME = "name:", HIDDEN = "hidden:";

    private InputLooks() {
    }

    /**
     * The port is what the owner names: the device on it gets another id when it is asleep or replaced. Only where
     * several devices share one port (behind a receiver) does each keep its own.
     */
    static String key(String port, String device, int devicesOnPort) {
        return devicesOnPort > 1 ? device : port;
    }

    /** "PlayStation · HDMI 1": the owner's name first, then the port. */
    static String label(String own, String port, String shown) {
        return own == null ? shown : own.equals(port) ? port : own + " \u00B7 " + port;
    }

    static String name(Context ctx, String key) {
        return prefs(ctx).getString(NAME + key, null);
    }

    /** An empty name is the TV's own again. */
    static void setName(Context ctx, String key, String name) {
        String clean = TileLooks.clean(name);
        if (clean.isEmpty()) prefs(ctx).edit().remove(NAME + key).apply();
        else prefs(ctx).edit().putString(NAME + key, clean).apply();
    }

    static boolean hidden(Context ctx, String key) {
        return prefs(ctx).getBoolean(HIDDEN + key, false);
    }

    static void setHidden(Context ctx, String key, boolean hidden) {
        if (hidden) prefs(ctx).edit().putBoolean(HIDDEN + key, true).apply();
        else prefs(ctx).edit().remove(HIDDEN + key).apply();
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
