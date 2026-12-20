package com.gathin.tvhome;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.provider.Settings;

import java.net.Inet4Address;
import java.net.InetAddress;

/**
 * Tordroid-CleanYourTV: wireless debugging back on after a TV restart, for the owner's own TV. Off by default, and
 * the setting only shows once WRITE_SECURE_SETTINGS was granted over ADB, which an ordinary user never does. It turns
 * adb_wifi_enabled on only while the TV is on the Wi-Fi network it was switched on from (the same IPv4 network and
 * router), so debugging is never opened on another network. Reading the network's name would need the location
 * permission; the address range and router identify the home network without it.
 */
final class AdbWifiKeeper {
    private static final String PREFS = "adb_wifi_keeper";
    private static final String KEY_NETWORK = "network";
    private static final String SETTING = "adb_wifi_enabled";
    /** A callback is waiting for the home Wi-Fi to come up; one per process is enough. */
    private static ConnectivityManager.NetworkCallback waiting;

    private AdbWifiKeeper() {
    }

    static boolean granted(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    static boolean isOn(Context context) {
        return !prefs(context).getString(KEY_NETWORK, "").isEmpty();
    }

    /** Switches it on for the Wi-Fi network the TV is on now; false when the TV is not on Wi-Fi. */
    static boolean enable(Context context) {
        String network = currentWifi(context);
        if (network == null) return false;
        prefs(context).edit().putString(KEY_NETWORK, network).apply();
        restore(context);
        return true;
    }

    /** Stops putting it back. Wireless debugging itself is left as it is until the next restart. */
    static void disable(Context context) {
        prefs(context).edit().remove(KEY_NETWORK).apply();
        stopWaiting(context);
    }

    /** Called each time Home starts: on the home Wi-Fi, turn wireless debugging on; otherwise wait for it. */
    static void restore(Context context) {
        Context app = context.getApplicationContext();
        String saved = prefs(app).getString(KEY_NETWORK, "");
        if (saved.isEmpty() || !granted(app)) return;
        if (check(app, saved) || waiting != null) return;
        ConnectivityManager cm = app.getSystemService(ConnectivityManager.class);
        if (cm == null) return;
        waiting = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onLinkPropertiesChanged(Network network, LinkProperties properties) {
                if (check(app, prefs(app).getString(KEY_NETWORK, ""))) stopWaiting(app);
            }
        };
        try {
            cm.registerDefaultNetworkCallback(waiting);
        } catch (RuntimeException e) {
            waiting = null;
        }
    }

    /** True once nothing is left to do: debugging is on, or the switch was turned off. */
    private static boolean check(Context app, String saved) {
        if (saved.isEmpty()) return true;
        try {
            int now = Settings.Global.getInt(app.getContentResolver(), SETTING, 0);
            if (!shouldTurnOn(saved, currentWifi(app), now)) return now == 1;
            return Settings.Global.putInt(app.getContentResolver(), SETTING, 1);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Turn it on only when it is off and the TV is on the saved home network. */
    static boolean shouldTurnOn(String saved, String current, int setting) {
        return setting != 1 && !saved.isEmpty() && saved.equals(current);
    }

    private static void stopWaiting(Context context) {
        if (waiting == null) return;
        ConnectivityManager cm = context.getApplicationContext().getSystemService(ConnectivityManager.class);
        try {
            if (cm != null) cm.unregisterNetworkCallback(waiting);
        } catch (RuntimeException ignored) {
            // already unregistered
        }
        waiting = null;
    }

    /** The current Wi-Fi network as "network/prefix via router", or null when the TV is not on Wi-Fi. */
    private static String currentWifi(Context context) {
        ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
        if (cm == null) return null;
        Network network = cm.getActiveNetwork();
        NetworkCapabilities caps = network == null ? null : cm.getNetworkCapabilities(network);
        LinkProperties lp = network == null ? null : cm.getLinkProperties(network);
        if (caps == null || lp == null || !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return null;
        String range = null, router = null;
        for (LinkAddress address : lp.getLinkAddresses()) {
            if (address.getAddress() instanceof Inet4Address) {
                range = networkOf(address.getAddress().getAddress(), address.getPrefixLength());
                break;
            }
        }
        for (RouteInfo route : lp.getRoutes()) {
            InetAddress gateway = route.getGateway();
            if (route.isDefaultRoute() && gateway instanceof Inet4Address) {
                router = gateway.getHostAddress();
                break;
            }
        }
        return key(range, router);
    }

    /** "network/prefix via router", or null when either part is unknown. */
    static String key(String range, String router) {
        return range == null || router == null ? null : range + " via " + router;
    }

    /** The network an IPv4 address belongs to, e.g. 192.168.8.123/24 is "192.168.8.0/24". */
    static String networkOf(byte[] ip, int prefix) {
        if (ip == null || ip.length != 4 || prefix < 0 || prefix > 32) return null;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            int bits = Math.max(0, Math.min(8, prefix - 8 * i));
            int mask = bits == 0 ? 0 : (0xFF << (8 - bits)) & 0xFF;
            if (i > 0) out.append('.');
            out.append(ip[i] & mask);
        }
        return out.append('/').append(prefix).toString();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
