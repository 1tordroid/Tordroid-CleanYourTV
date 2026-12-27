package com.gathin.tvhome;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tordroid-CleanYourTV: Launcher settings > Theme. The focused theme fills the screen, OK takes it, Back keeps the one
 * in use. One full picture is in memory at a time; the cards hold small ones. Built in code, like Edit my line.
 */
public final class ThemesActivity extends Activity {
    private static final int PULSE = 0xE43FB0;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private float density;
    private String inUse, mood, shown;
    private ImageView back;
    /** What Home draws over a theme's picture. */
    private LiveArt birds;
    /** The owner's words, shown on every theme but Pulse, whose app name stands there; null when there are none. */
    private View line;
    private TextView name, about, keep;
    private boolean applying;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // locale
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        density = getResources().getDisplayMetrics().density;
        inUse = ThemeStore.current(this);
        mood = HomeCover.moodNow(this);
        List<String> ids = ThemeStore.choices(this);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        back = new ImageView(this);
        back.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(back);
        birds = new LiveArt(this);
        root.addView(birds);
        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0xF50B0A0C, 0xC00B0A0C, 0x300B0A0C, 0x500B0A0C}));
        root.addView(shade);

        Config cfg = Config.load(this);
        if (PersonalLine.shows(cfg.personalLineOn, cfg.personalLineText, cfg.personalLineEmoji)) {
            line = MainActivity.buildPersonalLineView(this, PersonalLine.compose(cfg.personalLineText, cfg.personalLineEmoji),
                    PersonalLine.emojiStart(cfg.personalLineText, cfg.personalLineEmoji), density);
            FrameLayout.LayoutParams under = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
            under.setMarginStart(dp(57));
            under.topMargin = dp(100);
            root.addView(line, under);
        }

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setGravity(Gravity.BOTTOM);
        name = label(56, R.string.font_medium, Color.WHITE);
        name.setLetterSpacing(-0.03f);
        about = label(18, R.string.font_regular, Color.WHITE);
        keep = label(15, R.string.font_regular, 0xFFE6E6E6);
        text.addView(name);
        text.addView(about, below(6));
        text.addView(keep, below(18));
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(dp(560), ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START);
        at.setMarginStart(dp(57));
        at.bottomMargin = dp(202);
        root.addView(text, at);
        TextView title = label(17, R.string.font_regular, 0xFFD6D6D6);
        title.setText(R.string.themes);
        FrameLayout.LayoutParams top = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        top.setMarginStart(dp(57));
        top.topMargin = dp(36);
        root.addView(title, top);

        LinearLayout row = new LinearLayout(this);
        row.setClipChildren(false);
        root.setClipChildren(false);
        View first = null;
        int gap = dp(16), width = (getResources().getDisplayMetrics().widthPixels - 2 * dp(57) - gap * (ids.size() - 1)) / ids.size();
        for (String id : ids) {
            View card = card(id, width);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (row.getChildCount() > 0) lp.setMarginStart(gap);
            row.addView(card, lp);
            if (id.equals(inUse)) first = card;
        }
        FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(150), Gravity.BOTTOM);
        bottom.setMargins(dp(57), 0, dp(57), dp(30));
        root.addView(row, bottom);
        setContentView(root);
        (first == null ? row.getChildAt(0) : first).requestFocus();
    }

    private View card(String id, int width) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setFocusable(true);
        card.setClickable(true);
        card.setDefaultFocusHighlightEnabled(false);
        ImageView small = new ImageView(this);
        small.setScaleType(ImageView.ScaleType.CENTER_CROP);
        small.setBackgroundColor(0xFF1B1D23);
        small.setClipToOutline(true);
        small.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(9));
            }
        });
        int height = Math.min(width * 9 / 16, dp(92));
        card.addView(small, new LinearLayout.LayoutParams(width, height));
        TextView title = label(16, R.string.font_medium, 0xFFD0D0D0);
        title.setText(title(id));
        card.addView(title, below(8));
        TextView note = label(12, R.string.font_regular, 0xFFB0B0B0);
        note.setText(id.equals(inUse) ? R.string.theme_in_use : note(id));
        note.setSingleLine(true);
        note.setEllipsize(android.text.TextUtils.TruncateAt.END);
        card.addView(note);
        card.setContentDescription(getString(title(id)) + ". " + getString(id.equals(inUse) ? R.string.theme_in_use : about(id)));
        GradientDrawable ring = new GradientDrawable();
        ring.setCornerRadius(dp(9));
        ring.setStroke(dp(3), Color.WHITE);
        card.setOnFocusChangeListener((v, focused) -> {
            small.setForeground(focused ? ring : null);
            title.setTextColor(focused ? Color.WHITE : 0xFFD0D0D0);
            if (focused) show(id);
        });
        card.setOnClickListener(v -> choose(id));
        worker.execute(() -> {
            Bitmap thumb = picture(id, 4);
            runOnUiThread(() -> small.setImageBitmap(thumb));
        });
        return card;
    }

    private void show(String id) {
        shown = id;
        if (line != null) line.setVisibility("pulse".equals(id) ? View.GONE : View.VISIBLE);
        name.setText(title(id));
        about.setText(about(id));
        keep.setText(id.equals(inUse) ? getString(R.string.theme_keys_same)
                : getString(R.string.theme_keys, getString(title(inUse))));
        worker.execute(() -> {
            if (!id.equals(shown)) return;   // the focus has moved on
            Bitmap full = picture(id, 1);
            LiveArt.Scene scene = ThemeStore.birds(this, id, mood, getResources().getDisplayMetrics().widthPixels,
                    getResources().getDisplayMetrics().heightPixels);
            runOnUiThread(() -> {
                if (!id.equals(shown) || isDestroyed()) return;
                birds.show(scene);
                back.setImageBitmap(full);
            });
        });
    }

    /** A theme's picture, a sample-th of its size; for one without, what the launcher draws, or null. */
    private Bitmap picture(String id, int sample) {
        if ("pulse".equals(id)) return pulse(1280 / sample, 720 / sample, PULSE);
        try (InputStream in = ThemeStore.picture(this, id, mood)) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            return in == null ? null : BitmapFactory.decodeStream(in, null, options);
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            return null;
        }
    }

    private static Bitmap pulse(int w, int h, int color) {
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0xFF07080B);
        Paint paint = new Paint(Paint.DITHER_FLAG);
        paint.setShader(new RadialGradient(w * 0.8f, h * 0.06f, w * 0.78f,
                new int[]{0xA6000000 | color, 0x47000000 | color, color}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(new LinearGradient(0, h * 0.28f, 0, h * 0.76f, 0x0007080B, 0xFF07080B, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        PulseLine line = new PulseLine(false);
        line.setColor(color);
        line.setBounds(0, 0, w, h);
        line.draw(canvas);
        return bitmap;
    }

    private void choose(String id) {
        if (applying) return;
        if (id.equals(inUse)) {
            finish();
            return;
        }
        applying = true;
        worker.execute(() -> {
            boolean done = false;
            try {
                ThemeStore.apply(getApplicationContext(), id);
                done = true;
            } catch (IOException | RuntimeException e) {
                Log.w("TvHome.Themes", "theme not changed", e);
            }
            // The picture over Google TV's home is of the old theme until Home was seen in the new one.
            Bitmap cover = !done ? null : "pulse".equals(id) ? pulse(1280, 720, 0x9AA0AA) : picture(id, 1);
            boolean ok = done;
            runOnUiThread(() -> chosen(ok, cover));
        });
    }

    private void chosen(boolean ok, Bitmap cover) {
        applying = false;
        if (!ok) {
            Toast.makeText(this, R.string.theme_failed, Toast.LENGTH_LONG).show();
            return;
        }
        HomeCover.themeChosen(this, cover);
        SharedPreferences choices = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        choices.edit().putLong(Config.SETTINGS_REVISION_KEY, choices.getLong(Config.SETTINGS_REVISION_KEY, 0) + 1).commit();
        HomeRedirectService.coverForTheme();
        // CLEAR_TASK: the Home of the old theme goes instead of being shown once more before it is rebuilt.
        startActivity(new Intent(this, MainActivity.class).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        finish();
    }

    @Override
    protected void onDestroy() {
        worker.shutdown();
        super.onDestroy();
    }

    static int title(String id) {
        switch (id) {
            case ThemeStore.FAMILY: return R.string.theme_family;
            case "pulse": return R.string.theme_pulse;
            case "ridgelines": return R.string.theme_ridgelines;
            case "stockholm": return R.string.theme_stockholm;
            case "tidal": return R.string.theme_tidal;
            default: return R.string.theme_mine;
        }
    }

    private static int note(String id) {
        switch (id) {
            case ThemeStore.FAMILY: return R.string.theme_family_note;
            case "pulse": return R.string.theme_pulse_note;
            case "ridgelines":
            case "stockholm": return R.string.theme_day_note;
            case "tidal": return R.string.theme_tidal_note;
            default: return R.string.theme_mine_note;
        }
    }

    private static int about(String id) {
        switch (id) {
            case ThemeStore.FAMILY: return R.string.theme_family_about;
            case "pulse": return R.string.theme_pulse_about;
            case "ridgelines": return R.string.theme_ridgelines_about;
            case "stockholm": return R.string.theme_stockholm_about;
            case "tidal": return R.string.theme_tidal_about;
            default: return R.string.theme_mine_about;
        }
    }

    private TextView label(int sp, int font, int color) {
        TextView view = new TextView(this);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTypeface(UiFont.get(this, font));
        view.setTextColor(color);
        return view;
    }

    private LinearLayout.LayoutParams below(int margin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(margin);
        return lp;
    }

    private int dp(int value) {
        return Math.round(value * density);
    }
}
