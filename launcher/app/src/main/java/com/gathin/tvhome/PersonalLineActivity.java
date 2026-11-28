package com.gathin.tvhome;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Tordroid-CleanYourTV: Launcher settings > Edit my line. The owner types a line with the TV keyboard, picks an
 * emoji from a short grid (or none; an emoji typed in the line works too), sees a preview, and switches it on or
 * off. Saved in its own preferences file (Config.PERSONAL_LINE_PREFS), so a theme push keeps it; Back leaves
 * without saving. Built in code: one small screen, no new layout file.
 */
public final class PersonalLineActivity extends Activity {
    private EditText input;
    private TextView toggle;
    private FrameLayout preview;
    private final TextView[] emojiViews = new TextView[PersonalLine.EMOJIS.length];
    private boolean on;
    private String emoji;
    private float density;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        density = getResources().getDisplayMetrics().density;
        Config cfg = Config.load(this);
        on = cfg.personalLineOn || !getSharedPreferences(Config.PERSONAL_LINE_PREFS, MODE_PRIVATE)
                .getBoolean(Config.PERSONAL_LINE_SET, false);
        emoji = cfg.personalLineEmoji;
        if (emoji.isEmpty() && cfg.personalLineText.isEmpty()) emoji = PersonalLine.EMOJIS[0];

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF101419);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(72), dp(38), dp(72), dp(38));
        scroll.addView(page, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText(R.string.personal_line_settings);
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34);
        page.addView(title);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(PersonalLine.MAX_CHARS)});
        input.setHint(R.string.personal_line_hint);
        input.setHintTextColor(0xFF8A96A0);
        input.setTextColor(Color.WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        input.setPadding(dp(18), dp(12), dp(18), dp(12));
        GradientDrawable field = new GradientDrawable();
        field.setCornerRadius(dp(10));
        field.setColor(0xFF1C232B);
        field.setStroke(dp(2), 0xFF3A4652);
        input.setBackground(field);
        input.setText(cfg.personalLineText);
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(28);
        page.addView(input, inputLp);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { refreshPreview(); }
        });

        TextView emojiLabel = caption(R.string.personal_line_emoji_label);
        page.addView(emojiLabel);
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < PersonalLine.EMOJIS.length; i++) {
            final String e = PersonalLine.EMOJIS[i];
            TextView chip = new TextView(this, null, 0, R.style.SettingsColumnChoice);
            chip.setText(e.isEmpty() ? getString(R.string.personal_line_none) : e);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, e.isEmpty() ? 16 : 22);
            if ("♥".equals(e)) chip.setTextColor(PersonalLine.HEART_COLOR);
            chip.setOnClickListener(v -> {
                emoji = e;
                refreshChoices();
                refreshPreview();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
            lp.setMarginEnd(i == PersonalLine.EMOJIS.length - 1 ? 0 : dp(8));
            grid.addView(chip, lp);
            emojiViews[i] = chip;
        }
        page.addView(grid);

        toggle = new TextView(this, null, 0, R.style.SettingsRow);
        toggle.setOnClickListener(v -> {
            on = !on;
            refreshChoices();
            refreshPreview();
        });
        page.addView(toggle, rowParams(dp(28)));

        page.addView(caption(R.string.personal_line_preview));
        preview = new FrameLayout(this);
        GradientDrawable sky = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF000000, 0xFF241A12});
        sky.setCornerRadius(dp(10));
        preview.setBackground(sky);
        preview.setPadding(dp(24), dp(10), dp(24), dp(10));
        page.addView(preview, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(88)));

        TextView save = new TextView(this, null, 0, R.style.SettingsRow);
        save.setText(R.string.personal_line_save);
        save.setOnClickListener(v -> save());
        page.addView(save, rowParams(dp(28)));

        setContentView(scroll);
        refreshChoices();
        refreshPreview();
        input.requestFocus();
    }

    private TextView caption(int text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFFACB8C1);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setPadding(0, dp(24), 0, dp(8));
        return t;
    }

    private LinearLayout.LayoutParams rowParams(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.topMargin = top;
        return lp;
    }

    private void refreshChoices() {
        for (int i = 0; i < emojiViews.length; i++) emojiViews[i].setSelected(PersonalLine.EMOJIS[i].equals(emoji));
        toggle.setText(on ? R.string.personal_line_on : R.string.personal_line_off);
        toggle.setSelected(on);
    }

    private void refreshPreview() {
        try {
            preview.removeAllViews();
            String typed = input.getText() == null ? "" : input.getText().toString();
            if (!PersonalLine.shows(on, typed, emoji)) return;
            TextView line = MainActivity.buildPersonalLineView(this,
                    PersonalLine.compose(typed, emoji), PersonalLine.emojiStart(typed, emoji), density);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT, Gravity.LEFT | Gravity.CENTER_VERTICAL);
            preview.addView(line, lp);
        } catch (RuntimeException ignored) {
            // A preview that cannot be drawn is left empty; saving still works.
        }
    }

    private void save() {
        String typed = input.getText() == null ? "" : input.getText().toString();
        getSharedPreferences(Config.PERSONAL_LINE_PREFS, MODE_PRIVATE).edit()
                .putBoolean(Config.PERSONAL_LINE_SET, true)
                .putBoolean("personal_line", on)
                .putString("personal_line_text", PersonalLine.clean(typed))
                .putString("personal_line_emoji", PersonalLine.cleanEmoji(emoji))
                .apply();
        // Home rebuilds when this count moves (MainActivity#onResume), as after any Launcher settings change.
        SharedPreferences choices = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        choices.edit().putLong(Config.SETTINGS_REVISION_KEY, choices.getLong(Config.SETTINGS_REVISION_KEY, 0) + 1).apply();
        Toast.makeText(this, R.string.personal_line_saved, Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private int dp(int v) {
        return Math.round(v * density);
    }
}
