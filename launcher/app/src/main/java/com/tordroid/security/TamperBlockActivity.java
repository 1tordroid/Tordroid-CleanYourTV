package com.tordroid.security;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shown instead of every screen of a modified or re-signed copy (see {@link TamperGuard}), every time it opens.
 * The launcher never loads. The two buttons are the way out: remove the app, or pick another Home.
 */
public final class TamperBlockActivity extends Activity {

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        float dp = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.BLACK);
        int pad = (int) (48 * dp);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("This copy of CleanYourTV has been modified");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);

        TextView body = new TextView(this);
        body.setText("It is not the official app, so it will not run. Remove it and install CleanYourTV only from "
                + "cleanyourtv.tordroid.com or the official GitHub releases.");
        body.setTextColor(0xFFB8C2BE);
        body.setTextSize(18);
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, (int) (16 * dp), 0, (int) (32 * dp));

        Button remove = new Button(this);
        remove.setText("Remove this app");
        remove.setOnClickListener(v -> open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null))));

        Button home = new Button(this);
        home.setText("Choose another Home");
        home.setOnClickListener(v -> open(new Intent(Settings.ACTION_HOME_SETTINGS)));

        root.addView(title);
        root.addView(body);
        root.addView(remove);
        root.addView(home);
        setContentView(root);
        remove.requestFocus();   // the TV remote lands on a button straight away
    }

    private void open(Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // Some TV firmware has no page for that action: fall back to the main settings screen.
            startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }
}
