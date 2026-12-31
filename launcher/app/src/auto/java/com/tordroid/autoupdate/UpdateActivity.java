package com.tordroid.autoupdate;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Auto edition only, and only where Android asks before an update: Update now goes on to Android's question, Skip
 * (or Back) offers the same version again after three days. Home stays fully usable either way.
 */
public final class UpdateActivity extends Activity {
    private Intent prompt;
    private float dp;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prompt = AutoUpdateInit.pendingPrompt;
        AutoUpdateInit.pendingPrompt = null;   // taken: the Home button leaves this page, and it must not come straight back
        if (prompt == null) {   // the process was restarted: the next daily check offers it again
            finish();
            return;
        }
        dp = getResources().getDisplayMetrics().density;
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding((int) (28 * dp), (int) (24 * dp), (int) (28 * dp), (int) (20 * dp));
        page.setBackground(shape(0xFF1E1F25, 0xFF3A3B42, 26));
        String name = getSharedPreferences("auto_update", MODE_PRIVATE).getString("offered_name", "");
        text(page, "CleanYourTV has an update", 22, 0xFFF4F2EC);
        text(page, "Version " + name + " is ready. Your theme, your line and your settings stay as they are.", 15, 0xFFCFC6B0);
        if (!getPackageManager().canRequestPackageInstalls()) {
            // Some Androids ask to update as soon as the switch is on, and Back would then mean no.
            text(page, "The first time, your TV asks if CleanYourTV may install updates. Choose Settings, switch it on, then "
                    + "choose Update. If your TV does not ask about the update by itself, press Back once.", 15, 0xFFCFC6B0);
        }
        LinearLayout row = new LinearLayout(this);
        row.setPadding(0, (int) (10 * dp), 0, 0);
        Button now = button(row, "Update now");
        now.setOnClickListener(v -> update());
        button(row, "Skip").setOnClickListener(v -> onBackPressed());
        page.addView(row);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF05070D);
        scroll.setFillViewport(true);
        FrameLayout middle = new FrameLayout(this);
        middle.addView(page, new FrameLayout.LayoutParams((int) (480 * dp), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        scroll.addView(middle);
        setContentView(scroll);
        now.requestFocus();
    }

    private void update() {
        try {
            startActivity(prompt.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            android.util.Log.w(Updater.TAG, "Android's question did not open; the next daily check offers the update again", e);
        }
        finish();
    }

    /** Back means Skip. */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        Updater.skip(this);
        finish();
    }

    private void text(LinearLayout page, String value, int size, int color) {
        TextView line = new TextView(this);
        line.setText(value);
        line.setTextSize(size);
        line.setTextColor(color);
        line.setPadding(0, 0, 0, (int) (12 * dp));
        page.addView(line);
    }

    private GradientDrawable shape(int fill, int line, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(radius * dp);
        shape.setStroke(2, line);
        return shape;
    }

    private Button button(LinearLayout row, String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setStateListAnimator(null);
        StateListDrawable look = new StateListDrawable();
        look.addState(new int[] {android.R.attr.state_focused}, shape(0xFFF5F3EE, 0xFFF5F3EE, 18));
        look.addState(new int[0], shape(0xFF2A2B32, 0xFF2A2B32, 18));
        button.setBackground(look);
        button.setTextColor(new ColorStateList(new int[][] {{android.R.attr.state_focused}, {}}, new int[] {0xFF15161A, 0xFFF4F2EC}));
        button.setPadding((int) (22 * dp), 0, (int) (22 * dp), 0);
        button.setMinHeight((int) (44 * dp));   // taller with large text
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        at.setMarginEnd((int) (10 * dp));
        row.addView(button, at);
        return button;
    }
}
