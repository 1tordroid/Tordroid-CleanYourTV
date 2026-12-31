package com.gathin.tvhome;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Tordroid-CleanYourTV: the guided first run. Welcome, then 1 the Home button helper, 2 Home and the family theme,
 * 3 your own line, 4 Start. The steps live in {@link FirstRunSteps}; the current one is saved after every move, so
 * leaving in the middle resumes there. Every action is guarded: a refused prompt or a missing settings screen only
 * moves on. Launcher settings > Setup guide opens it again later.
 */
public final class FirstRunActivity extends Activity {
    static final String PREFS = Config.PERSONAL_LINE_PREFS;
    static final String STEP = "first_run_step";
    /** How many times Home opened the guide by itself; after a few, it stops doing so (crash safety). */
    static final String AUTO_OPENS = "first_run_auto_opens";
    private static final int REQUEST_HOME_ROLE = 41;

    private SharedPreferences prefs;
    private int step;
    private boolean waitingForSettings;
    private float density;
    private LinearLayout page;

    /** Called by Home on start: opens the guide while it is not finished, at most a few times by itself. */
    static boolean openIfNeeded(Activity home) {
        try {
            SharedPreferences p = home.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            int opens = p.getInt(AUTO_OPENS, 0);
            if (!FirstRunSteps.shouldShow(p.getInt(STEP, FirstRunSteps.WELCOME), opens >= 5)) return false;
            p.edit().putInt(AUTO_OPENS, opens + 1).apply();
            home.startActivity(new Intent(home, FirstRunActivity.class));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    static boolean finished(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(STEP, FirstRunSteps.WELCOME)
                == FirstRunSteps.DONE;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        density = getResources().getDisplayMetrics().density;
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        step = FirstRunSteps.restore(prefs.getInt(STEP, FirstRunSteps.WELCOME));
        // Opened again from Launcher settings after finishing: start from the welcome screen.
        if (step == FirstRunSteps.DONE) step = FirstRunSteps.WELCOME;
        if (state != null) waitingForSettings = state.getBoolean("waiting", false);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(0xFF101419);
        page.setPadding(dp(96), dp(64), dp(96), dp(48));
        setContentView(page);
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("waiting", waitingForSettings);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (waitingForSettings && (step == FirstRunSteps.ALLOW_HOME || step == FirstRunSteps.ALLOW_HOME_RETRY)) {
            waitingForSettings = false;
            move(FirstRunSteps.RETURNED);
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == REQUEST_HOME_ROLE && step == FirstRunSteps.SET_UP) move(FirstRunSteps.NEXT);
    }

    private void move(int choice) {
        step = FirstRunSteps.next(step, choice, HomeRedirectService.enabled(this));
        prefs.edit().putInt(STEP, step).apply();
        if (step == FirstRunSteps.DONE) {
            openHome();
            return;
        }
        render();
    }

    private void render() {
        page.removeAllViews();
        int number = 0;
        String title;
        String body;
        String first;
        String second = null;
        Runnable onFirst;
        Runnable onSecond = () -> move(FirstRunSteps.SKIP);
        switch (step) {
            case FirstRunSteps.ALLOW_HOME:
            case FirstRunSteps.ALLOW_HOME_RETRY:
                number = 1;
                title = getString(R.string.first_run_home_title);
                body = getString(step == FirstRunSteps.ALLOW_HOME_RETRY ? R.string.first_run_home_still_off
                        : R.string.redirect_card_body) + "\n\n" + getString(R.string.redirect_card_disclosure);
                first = getString(step == FirstRunSteps.ALLOW_HOME_RETRY ? R.string.first_run_try_again
                        : R.string.redirect_card_open);
                second = getString(R.string.first_run_skip);
                onFirst = () -> {
                    waitingForSettings = true;
                    MainActivity.openAccessibilitySettings(this);
                };
                break;
            case FirstRunSteps.SET_UP:
                number = 2;
                title = getString(R.string.first_run_setup_title);
                body = getString(R.string.first_run_setup_body);
                first = getString(R.string.first_run_continue);
                onFirst = this::setUp;
                break;
            case FirstRunSteps.MY_LINE:
                number = 3;
                title = getString(R.string.first_run_line_title);
                body = getString(R.string.first_run_line_body);
                first = getString(R.string.personal_line_settings);
                second = getString(R.string.redirect_card_later);
                onFirst = () -> {
                    move(FirstRunSteps.NEXT);
                    open(new Intent(this, PersonalLineActivity.class));
                };
                onSecond = () -> move(FirstRunSteps.SKIP);
                break;
            case FirstRunSteps.START:
                number = 4;
                title = getString(R.string.first_run_start_title);
                body = getString(R.string.first_run_start_body);
                first = getString(R.string.first_run_start);
                onFirst = () -> move(FirstRunSteps.NEXT);
                break;
            default:
                title = getString(R.string.first_run_welcome_title);
                body = getString(R.string.first_run_welcome_body);
                first = getString(R.string.first_run_begin);
                second = getString(R.string.first_run_skip);
                onFirst = () -> move(FirstRunSteps.NEXT);
                break;
        }
        if (number > 0) page.addView(text(getString(R.string.first_run_step, number), 15, 0xFFACB8C1));
        TextView t = text(title, 34, Color.WHITE);
        t.setPadding(0, dp(8), 0, dp(18));
        page.addView(t);
        TextView words = text(body, 18, 0xFFD5DCE2);
        page.addView(words);
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.START);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(36);
        page.addView(buttons, blp);
        TextView a = button(first, onFirst);
        buttons.addView(a, buttonParams());
        if (second != null) buttons.addView(button(second, onSecond), buttonParams());
        if (step == FirstRunSteps.WELCOME) addAbout();
        // A long step must not push its buttons off the screen: its text gets smaller until everything fits.
        android.util.DisplayMetrics screen = getResources().getDisplayMetrics();
        for (int sp = 17; sp >= 13; sp--) {
            page.measure(View.MeasureSpec.makeMeasureSpec(screen.widthPixels, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            if (page.getMeasuredHeight() <= screen.heightPixels) break;
            words.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        }
        a.requestFocus();
    }

    /** Who made it, under the first step: the two links, then the credits. */
    private void addAbout() {
        TextView by = text(getString(R.string.made_by), 15, 0xFFACB8C1);
        by.setPadding(0, dp(28), 0, dp(8));
        page.addView(by);
        LinearLayout links = new LinearLayout(this);
        links.addView(button(getString(R.string.made_by_github), () -> web("github.com/1tordroid")), buttonParams());
        links.addView(button(getString(R.string.made_by_site), () -> web("tordroid.com")), buttonParams());
        page.addView(links);
        TextView credits = text(getString(R.string.credits), 13, 0xFFACB8C1);
        credits.setPadding(0, dp(16), 0, 0);
        page.addView(credits);
    }

    /** Opens a web page; a TV without a browser gets the address to read instead. */
    private void web(String address) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://" + address)));
        } catch (RuntimeException e) {
            android.widget.Toast.makeText(this, getString(R.string.made_by_no_browser, address),
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private void setUp() {
        DefaultTheme.seedOnce(this);
        // Become the Home app where the TV offers the choice (Android 10+); a refusal or no dialog just goes on.
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                RoleManager roles = getSystemService(RoleManager.class);
                if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME) && !roles.isRoleHeld(RoleManager.ROLE_HOME)) {
                    startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), REQUEST_HOME_ROLE);
                    return;
                }
            }
        } catch (RuntimeException ignored) {
            // no prompt on this TV
        }
        move(FirstRunSteps.NEXT);
    }

    private void openHome() {
        open(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        finish();
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (RuntimeException ignored) {
            // nothing to open; the guide stays
        }
    }

    private TextView text(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    private TextView button(String label, Runnable action) {
        TextView b = new TextView(this, null, 0, R.style.SettingsRow);
        b.setText(label);
        b.setGravity(Gravity.CENTER);
        b.setOnClickListener(v -> {
            try {
                action.run();
            } catch (RuntimeException ignored) {
                // a step that fails leaves the guide where it is
            }
        });
        return b;
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(300), dp(52));
        lp.setMarginEnd(dp(16));
        return lp;
    }

    private int dp(int v) {
        return Math.round(v * density);
    }

    @Override
    public void onBackPressed() {
        // Leave for now; Home or Launcher settings > Setup guide resumes at this step.
        finish();
    }
}
