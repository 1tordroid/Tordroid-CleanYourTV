package com.gathin.tvhome;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

/**
 * Tordroid-CleanYourTV: "app_redirects" in a theme's config.json, for one owner's own TV, never set by default.
 * {"com.mitv.tvhome.mitvplus": "com.tordroid.droidstream.tv.OPEN_LIVE_TV"} means: when that app comes to the front
 * (on that TV, its remote button opens it), open whichever installed app answers the action instead. No key filter
 * is involved, so held keys keep repeating.
 */
final class AppRedirect {
    private AppRedirect() {
    }

    /** The package to action map from the theme's JSON text; empty when unset or unreadable. */
    static Map<String, String> parse(String json) {
        if (json == null || json.isEmpty()) return Collections.emptyMap();
        try {
            JSONObject o = new JSONObject(json);
            Map<String, String> out = new HashMap<>();
            for (java.util.Iterator<String> it = o.keys(); it.hasNext(); ) {
                String pkg = it.next();
                String action = o.optString(pkg, "");
                if (!pkg.isEmpty() && !action.isEmpty()) out.put(pkg, action);
            }
            return out;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    /** Of the packages answering the action, the released app first, a ".debug" build only when it is the only one. */
    static String pick(List<String> packages) {
        String debug = null;
        for (String p : packages) {
            if (p == null) continue;
            if (!p.endsWith(".debug")) return p;
            if (debug == null) debug = p;
        }
        return debug;
    }
}
