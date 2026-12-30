package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Tordroid-CleanYourTV: an own name and an own picture for a tile (hold OK on it). Kept in this app's own storage, so a
 * theme never overwrites them; the original comes back with one press, or by itself when the picture cannot be read.
 */
final class TileLooks {
    static final int MAX_NAME = 40;
    /** An own picture is kept at the size a tile is drawn at, whatever the photo's own size was. */
    static final int WIDTH = 480, HEIGHT = 270;
    private static final String PREFS = "tile_looks", NAME = "name:", PICTURE = "picture:";
    private static final String ICON = "icon", OWN = "own";

    private TileLooks() {
    }

    /** The owner's name for this app's tile, or null. */
    static String name(Context ctx, String pkg) {
        return prefs(ctx).getString(NAME + pkg, null);
    }

    /** An empty name is the app's own again. */
    static void setName(Context ctx, String pkg, String name) {
        String clean = clean(name);
        if (clean.isEmpty()) prefs(ctx).edit().remove(NAME + pkg).apply();
        else prefs(ctx).edit().putString(NAME + pkg, clean).apply();
    }

    static String clean(String name) {
        String clean = name == null ? "" : name.trim();
        return clean.length() > MAX_NAME ? clean.substring(0, MAX_NAME) : clean;
    }

    static boolean usesIcon(Context ctx, String pkg) {
        return ICON.equals(prefs(ctx).getString(PICTURE + pkg, null));
    }

    static boolean changed(Context ctx, String pkg) {
        return prefs(ctx).contains(PICTURE + pkg);
    }

    static void useIcon(Context ctx, String pkg) {
        prefs(ctx).edit().putString(PICTURE + pkg, ICON).apply();
        delete(ctx, pkg);
    }

    static void useOriginal(Context ctx, String pkg) {
        prefs(ctx).edit().remove(PICTURE + pkg).apply();
        delete(ctx, pkg);
    }

    /** The owner's picture for this tile, or null: none chosen, or it cannot be read. */
    static Drawable picture(Context ctx, String pkg) {
        if (!OWN.equals(prefs(ctx).getString(PICTURE + pkg, null))) return null;
        Bitmap bitmap = BitmapFactory.decodeFile(file(ctx, pkg).getPath());
        return bitmap == null ? null : new BitmapDrawable(ctx.getResources(), bitmap);
    }

    /** Copies a picture small. False when it cannot be read; the tile then stays as it was. Not on the main thread. */
    static boolean usePicture(Context ctx, String pkg, Uri source) {
        File out = file(ctx, pkg), part = new File(out.getPath() + ".part");
        try {
            BitmapFactory.Options size = new BitmapFactory.Options();
            size.inJustDecodeBounds = true;
            try (InputStream in = ctx.getContentResolver().openInputStream(source)) {
                BitmapFactory.decodeStream(in, null, size);
            }
            if (size.outWidth <= 0 || size.outHeight <= 0) return false;
            BitmapFactory.Options small = new BitmapFactory.Options();
            small.inSampleSize = sample(size.outWidth, size.outHeight);
            Bitmap read;
            try (InputStream in = ctx.getContentResolver().openInputStream(source)) {
                read = BitmapFactory.decodeStream(in, null, small);
            }
            if (read == null) return false;
            Bitmap tile = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
            int[] c = crop(read.getWidth(), read.getHeight());
            new Canvas(tile).drawBitmap(read, new Rect(c[0], c[1], c[2], c[3]), new Rect(0, 0, WIDTH, HEIGHT),
                    new Paint(Paint.FILTER_BITMAP_FLAG));
            File dir = out.getParentFile();
            if (dir == null || !dir.isDirectory() && !dir.mkdirs()) return false;
            try (FileOutputStream to = new FileOutputStream(part)) {
                if (!tile.compress(Bitmap.CompressFormat.PNG, 100, to)) return false;
            }
            if (!part.renameTo(out)) return false;
            prefs(ctx).edit().putString(PICTURE + pkg, OWN).apply();
            return true;
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            return false;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            part.delete();
        }
    }

    /** How much smaller to read a picture: never below the tile's own size. */
    static int sample(int width, int height) {
        int by = 1;
        while (width / (by * 2) >= WIDTH && height / (by * 2) >= HEIGHT) by *= 2;
        return by;
    }

    /** The middle of a picture in the tile's shape: left, top, right, bottom. */
    static int[] crop(int width, int height) {
        int w = Math.min(width, Math.max(1, Math.round(height * (float) WIDTH / HEIGHT)));
        int h = Math.min(height, Math.max(1, Math.round(width * (float) HEIGHT / WIDTH)));
        int left = (width - w) / 2, top = (height - h) / 2;
        return new int[] {left, top, left + w, top + h};
    }

    private static File file(Context ctx, String pkg) {
        return new File(new File(ctx.getFilesDir(), "tile_pictures"), pkg + ".png");
    }

    private static void delete(Context ctx, String pkg) {
        //noinspection ResultOfMethodCallIgnored
        file(ctx, pkg).delete();
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
