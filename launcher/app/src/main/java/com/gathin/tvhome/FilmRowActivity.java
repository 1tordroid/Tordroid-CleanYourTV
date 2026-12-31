package com.gathin.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
 * Tordroid-CleanYourTV: Continue watching, over the lower half of Home. The posters stand still, are read once at the
 * size they are shown in, and go with the page. OK opens the title in its app; holding OK takes it out of the row.
 */
public final class FilmRowActivity extends Activity {
    private static final int MAX_POSTER = 3 * 1024 * 1024;
    /** Behind a title without a picture. */
    private static final int[] PLAIN = {0xFF8D3B2A, 0xFF2F6F63, 0xFFB07A2C, 0xFF4A4F86, 0xFF7D3557, 0xFF56643A};
    private final ExecutorService worker = Executors.newFixedThreadPool(2);
    /** Apart from worker, so a slow source never holds up the pictures the TV already has. */
    private final ExecutorService web = Executors.newFixedThreadPool(2);
    /** Sources that did not answer: not asked again while this page is open. */
    private final Set<String> down = ConcurrentHashMap.newKeySet();
    private float density;
    private LinearLayout row;
    private TextView empty;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // locale
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        density = getResources().getDisplayMetrics().density;
        FrameLayout root = new FrameLayout(this);
        root.setOnClickListener(v -> finish());
        root.setFocusable(false);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(0xF20C0D10);
        panel.setPadding(0, dp(18), 0, dp(20));
        TextView title = label(20, R.string.font_medium, Color.WHITE);
        title.setText(R.string.films_title);
        title.setPadding(dp(50), 0, 0, dp(10));
        panel.addView(title);
        empty = label(15, R.string.font_regular, 0xFFC8C8C8);
        empty.setPadding(dp(50), dp(8), dp(50), dp(20));
        empty.setText(R.string.films_loading);
        panel.addView(empty);
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setFocusable(false);
        scroll.setPadding(dp(46), 0, dp(46), 0);
        row = new LinearLayout(this);
        scroll.addView(row);
        panel.addView(scroll);
        root.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        setContentView(root);
        worker.execute(() -> {
            List<FilmRow.Film> films = FilmRow.read(getApplicationContext());
            runOnUiThread(() -> show(films));
            PosterCache.tidy(PosterCache.dir(this), System.currentTimeMillis());
        });
    }

    private void show(List<FilmRow.Film> films) {
        if (isDestroyed()) return;
        empty.setVisibility(films.isEmpty() ? View.VISIBLE : View.GONE);
        empty.setText(R.string.films_none);
        for (int i = 0; i < films.size(); i++) row.addView(card(films.get(i), PLAIN[i % PLAIN.length]));
        if (row.getChildCount() > 0) row.getChildAt(0).requestFocus();
    }

    private View card(FilmRow.Film film, int plain) {
        int width = dp(100), height = dp(148);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(4), dp(4), dp(10), 0);
        card.setFocusable(true);
        card.setDefaultFocusHighlightEnabled(false);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(plain);
        frame.setClipToOutline(true);
        frame.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(8));
            }
        });
        ImageView poster = new ImageView(this);
        poster.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(poster);
        if (film.progress > 0) {
            View bar = new View(this);
            bar.setBackgroundColor(Color.WHITE);
            frame.addView(bar, new FrameLayout.LayoutParams(Math.max(dp(4), width * film.progress / 100), dp(4), Gravity.BOTTOM | Gravity.START));
        }
        GradientDrawable ring = new GradientDrawable();
        ring.setCornerRadius(dp(8));
        ring.setStroke(dp(3), Color.WHITE);
        card.setOnFocusChangeListener((v, focused) -> frame.setForeground(focused ? ring : null));
        card.addView(frame, new LinearLayout.LayoutParams(width, height));
        String app = appName(film.pkg);
        card.addView(line(film.title, 13, R.string.font_medium, Color.WHITE, width));
        card.addView(line(film.part.isEmpty() ? app : film.part + ", " + app, 11, R.string.font_regular, 0xFFBDBDBD, width));
        card.setContentDescription(film.title + ". " + film.part + ". " + app);
        card.setOnClickListener(v -> open(film));
        card.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this).setTitle(film.title).setMessage(R.string.films_remove_ask)
                    .setPositiveButton(R.string.films_remove, (d, w) -> {
                        FilmRow.takeOut(this, film);
                        row.removeView(card);
                        if (row.getChildCount() == 0) empty.setVisibility(View.VISIBLE);
                    }).setNegativeButton(android.R.string.cancel, null).show();
            return true;
        });
        if (film.poster != null) worker.execute(() -> {
            boolean onWeb = film.poster.startsWith("https:");
            File kept = PosterCache.file(PosterCache.dir(this), film.poster);
            Bitmap known = onWeb ? kept(kept) : poster(film.poster, width, height);
            show(poster, known);
            // A damaged copy gives no picture and is fetched again, however young it is.
            if (!onWeb || FilmRow.net == null || known != null && PosterCache.fresh(kept, System.currentTimeMillis())) return;
            try {
                web.execute(() -> {
                    Bitmap picture = poster(film.poster, width, height);
                    show(poster, picture);
                    if (picture != null) keep(picture, kept);
                });
            } catch (RejectedExecutionException closed) {
                // the page is gone
            }
        });
        return card;
    }

    private void show(ImageView view, Bitmap picture) {
        if (picture != null) runOnUiThread(() -> view.setImageBitmap(picture));
    }

    private static BitmapFactory.Options small() {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        return options;
    }

    private static Bitmap kept(File file) {
        try {
            return BitmapFactory.decodeFile(file.getPath(), small());
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    /** Written beside its place and renamed, so a half-written picture is never shown. */
    private static void keep(Bitmap picture, File file) {
        File part = new File(file.getPath() + ".part");
        //noinspection ResultOfMethodCallIgnored
        file.getParentFile().mkdirs();
        boolean whole;
        try (FileOutputStream out = new FileOutputStream(part)) {
            whole = picture.compress(Bitmap.CompressFormat.JPEG, 88, out);
        } catch (IOException | OutOfMemoryError full) {
            whole = false;
        }
        //noinspection ResultOfMethodCallIgnored
        if (!whole || !part.renameTo(file)) part.delete();
    }

    private void open(FilmRow.Film film) {
        Intent intent = FilmRow.open(this, film);
        try {
            if (intent == null) throw new IllegalStateException("not its own app");
            startActivity(intent);
            LastOpened.record(this, film.pkg);
            finish();
        } catch (RuntimeException e) {
            Toast.makeText(this, getString(R.string.cant_open, film.title), Toast.LENGTH_SHORT).show();
        }
    }

    /** The picture at the size of its card; null when there is none, or it is on the web and this edition is offline. */
    private Bitmap poster(String address, int width, int height) {
        try {
            byte[] data;
            Uri uri = Uri.parse(address);
            if ("https".equals(uri.getScheme())) {
                FilmRow.Net net = FilmRow.net;
                if (net == null || down.contains(uri.getHost())) return null;
                try {
                    data = net.get(address, MAX_POSTER);
                } catch (IOException e) {
                    // No connection is about the source; anything else (404, too large) is about this one picture.
                    if (e instanceof UnknownHostException || e instanceof SocketException
                            || e instanceof SocketTimeoutException) down.add(uri.getHost());
                    return null;
                }
            } else if ("content".equals(uri.getScheme()) || "android.resource".equals(uri.getScheme())) {
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    data = in == null ? null : read(in);
                }
            } else {
                return null;
            }
            if (data == null || isDestroyed()) return null;
            BitmapFactory.Options options = small();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, options);
            options.inSampleSize = sample(options.outWidth, options.outHeight, width, height);
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeByteArray(data, 0, data.length, options);
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            return null;   // the card keeps its colour and its title
        }
    }

    /** The largest power of two that still fills the card. */
    static int sample(int w, int h, int width, int height) {
        int sample = 1;
        while (w / (sample * 2) >= width && h / (sample * 2) >= height) sample *= 2;
        return sample;
    }

    private static byte[] read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        for (int n; (n = in.read(buffer)) > 0; ) {
            out.write(buffer, 0, n);
            if (out.size() > MAX_POSTER) throw new IOException("too large");
        }
        return out.toByteArray();
    }

    private String appName(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    private TextView line(String text, int sp, int font, int color, int width) {
        TextView view = label(sp, font, color);
        view.setText(text);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setMaxWidth(width);
        view.setPadding(0, dp(4), 0, 0);
        return view;
    }

    private TextView label(int sp, int font, int color) {
        TextView view = new TextView(this);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTypeface(UiFont.get(this, font));
        view.setTextColor(color);
        return view;
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        web.shutdownNow();
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(value * density);
    }
}
