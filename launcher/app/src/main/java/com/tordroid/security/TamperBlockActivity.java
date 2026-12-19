package com.tordroid.security;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shown instead of every screen of a modified copy (see {@link TamperGuard}), every time it opens. The launcher never
 * loads, and after five seconds the app closes itself. The buttons point to the official download and offer a way out:
 * remove the app or pick another Home.
 */
public final class TamperBlockActivity extends Activity {

    static final String SITE = "https://cleanyourtv.tordroid.com/";
    static final String RELEASES = "https://github.com/1tordroid/Tordroid-CleanYourTV/releases";
    private static final int SECONDS = 5;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView countdown;
    private int left = SECONDS;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        float dp = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.BLACK);
        int pad = (int) (40 * dp);
        root.setPadding(pad, pad, pad, pad);

        root.addView(text("This copy of CleanYourTV has been modified", 26, Color.WHITE, 0));
        root.addView(text("It is not the official app, so it will not run. Download CleanYourTV from the official "
                + "source:", 18, 0xFFB8C2BE, (int) (12 * dp)));

        Button site = button("cleanyourtv.tordroid.com", v -> open(new Intent(Intent.ACTION_VIEW, Uri.parse(SITE))));
        Button github = button("GitHub releases", v -> open(new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES))));
        Button remove = button("Remove this app", v -> open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null))));
        Button home = button("Choose another Home", v -> open(new Intent(Settings.ACTION_HOME_SETTINGS)));
        Button exit = button("Exit", v -> exitNow());

        root.addView(row(site, github));
        root.addView(row(remove, home, exit));
        countdown = text("", 16, 0xFF8A9690, (int) (20 * dp));
        root.addView(countdown);
        setContentView(root);
        site.requestFocus();   // the TV remote lands on a button straight away
        tick();
    }

    private void tick() {
        if (left <= 0) {
            exitNow();
            return;
        }
        countdown.setText("Closing in " + left + " s");
        left--;
        handler.postDelayed(this::tick, 1000);
    }

    @Override
    public void onBackPressed() {
        exitNow();
    }

    /** Closes the task and ends the process: nothing of this copy keeps running. */
    private void exitNow() {
        handler.removeCallbacksAndMessages(null);
        finishAndRemoveTask();
        Process.killProcess(Process.myPid());
    }

    private void open(Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // No browser or no settings page for that action on this TV: the address stays on screen; for the
            // settings actions fall back to the main settings screen.
            if (!Intent.ACTION_VIEW.equals(intent.getAction())) {
                startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        }
    }

    private TextView text(String s, int sp, int color, int topPad) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, topPad, 0, topPad);
        return t;
    }

    private Button button(String label, android.view.View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(click);
        return b;
    }

    private LinearLayout row(Button... buttons) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER);
        for (Button b : buttons) r.addView(b);
        return r;
    }
}
