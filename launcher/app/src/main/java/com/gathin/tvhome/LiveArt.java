package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;

/**
 * Tordroid-CleanYourTV: birds over a line-art wallpaper, in the colour of its lines. A theme asks for them per picture
 * in config.json: <pre>"live_art": {"morning.jpg": {"birds": "high", "hearts": [[878, 452, 25]]}}</pre>
 * Four fly at the top ("low" sits a little lower). One sits on the right-most of the picture's hearts: [x, y, radius],
 * in thousandths of the width, the height and the width. A picture with hearts but no "birds" (the night) has only that
 * one.
 *
 * Nothing moves, so nothing is drawn again while Home is open. The other names an older theme may list here (pulse,
 * sun, moon, stars) were motion and are ignored; what they lit is part of the picture and stays.
 */
final class LiveArt extends View {
    /** Positions are in a picture this wide. */
    private static final int WORK = 960;

    static final class Scene {
        final boolean flying, low;
        final int color;
        /** Where the sitting bird's feet are, or null without a heart. */
        final float[] perch;

        Scene(boolean flying, boolean low, int color, float[] perch) {
            this.flying = flying;
            this.low = low;
            this.color = color;
            this.perch = perch;
        }
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wing = new Path();
    private Scene scene;

    LiveArt(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    void show(Scene next) {
        scene = next;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (scene == null) return;
        float scale = getWidth() / (float) WORK;
        canvas.save();
        canvas.scale(scale, scale);
        paint.setColor(scene.color);
        paint.setStrokeWidth(2f);
        // Above the two grown-ups, between the clock and the round buttons at the top right.
        float y = scene.low ? 4 : 0;
        if (scene.flying) {
            bird(canvas, 538, y + 36, 12);
            bird(canvas, 573, y + 24, 9);
            bird(canvas, 638, y + 56, 11);
            bird(canvas, 668, y + 44, 8);
        }
        if (scene.perch != null) sittingBird(canvas, scene.perch[0], scene.perch[1]);
        canvas.restore();
    }

    private void bird(Canvas canvas, float x, float y, float span) {
        float tip = -span * 0.3f;
        wing.rewind();
        wing.moveTo(x - span, y + tip);
        wing.quadTo(x - span * 0.5f, y + tip * 0.6f - span * 0.3f, x, y);
        wing.quadTo(x + span * 0.5f, y + tip * 0.6f - span * 0.3f, x + span, y + tip);
        canvas.drawPath(wing, paint);
    }

    /** A small bird seen from the side, its feet at x, y. */
    private void sittingBird(Canvas canvas, float x, float y) {
        canvas.save();
        canvas.translate(x, y);
        paint.setStrokeWidth(1.5f);
        wing.rewind();
        wing.moveTo(15, -16.5f);                    // the beak
        wing.lineTo(11.5f, -18.5f);
        wing.quadTo(9, -22.5f, 5, -21);             // head
        wing.quadTo(1.5f, -19.5f, 0, -15);
        wing.quadTo(-5, -13, -9, -7);               // back
        wing.lineTo(-18, -2);                       // tail
        wing.lineTo(-15.5f, -0.5f);
        wing.lineTo(-8, -3.5f);
        wing.quadTo(-3, -1, 3, -2.5f);              // belly
        wing.quadTo(10, -5, 11, -11);               // breast
        wing.quadTo(11.3f, -13.5f, 11.5f, -15);
        wing.close();
        wing.moveTo(-10, -5.5f);                    // the folded wing
        wing.quadTo(0, -6, 2, -13);
        wing.quadTo(6, -7, -2, -5.2f);
        wing.moveTo(0, -2);                         // legs
        wing.lineTo(0, 1.5f);
        wing.moveTo(3.5f, -2.5f);
        wing.lineTo(3.8f, 1.8f);
        canvas.drawPath(wing, paint);
        paint.setStrokeWidth(2f);
        canvas.drawPoint(8, -17.8f, paint);         // the eye
        canvas.restore();
    }

    /** The feet's place on the right-most heart, a little left of its middle, or null. */
    static float[] perch(int[][] hearts, float width, float height) {
        int[] right = null;
        for (int[] heart : hearts) if (heart != null && (right == null || heart[0] > right[0])) right = heart;
        if (right == null) return null;
        return new float[] {right[0] * width / 1000f - 7, right[1] * height / 1000f - right[2] * width / 2000f};
    }

    private static int[][] hearts(JSONArray array) {
        int[][] out = new int[array == null ? 0 : array.length()][];
        for (int i = 0; i < out.length; i++) {
            JSONArray heart = array.optJSONArray(i);
            if (heart != null && heart.length() == 3) out[i] = new int[] {heart.optInt(0), heart.optInt(1), heart.optInt(2)};
        }
        return out;
    }

    /** The birds for one picture (off the UI thread), or null when it asks for none or is not the screen's shape. */
    static Scene prepare(File file, String liveArt, int screenWidth, int screenHeight) {
        try {
            JSONObject spec = new JSONObject(liveArt).optJSONObject(file.getName());
            String birds = spec == null ? "" : spec.optString("birds");
            boolean flying = "high".equals(birds) || "low".equals(birds);
            int[][] hearts = hearts(spec == null ? null : spec.optJSONArray("hearts"));
            if (!flying && hearts.length == 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), options);
            int w = options.outWidth, h = options.outHeight;
            if (w <= 0 || h <= 0 || Math.abs(w * (long) screenHeight - h * (long) screenWidth) > w * (long) screenHeight / 100) return null;
            options.inJustDecodeBounds = false;
            options.inSampleSize = Math.max(1, Integer.highestOneBit(w / 640));
            Bitmap small = BitmapFactory.decodeFile(file.getPath(), options);
            if (small == null) return null;
            int[] pixels = new int[small.getWidth() * small.getHeight()];
            if (hearts.length == 0) {
                small.getPixels(pixels, 0, small.getWidth(), 0, 0, small.getWidth(), small.getHeight());
            } else {   // the line the bird sits on: elsewhere the picture may have other colours
                int sw = small.getWidth(), sh = small.getHeight(), side = Math.min(Math.min(sw, sh), Math.max(4, sw / 20));
                int[] heart = {500, 500, 0};
                for (int[] other : hearts) if (other != null && (heart[2] == 0 || other[0] > heart[0])) heart = other;
                int x = Math.max(0, Math.min(sw - side, heart[0] * sw / 1000 - side / 2));
                int y = Math.max(0, Math.min(sh - side, heart[1] * sh / 1000 - side / 2));
                pixels = new int[side * side];
                small.getPixels(pixels, 0, side, x, y, side, side);
            }
            small.recycle();
            return new Scene(flying, "low".equals(birds), brightest(pixels),
                    perch(hearts, WORK, WORK * (float) h / w));
        } catch (Exception | OutOfMemoryError failure) {
            return null;
        }
    }

    /** The colour of the picture's lines: the mean of its brightest pixels, so that one odd pixel does not decide. */
    static int brightest(int[] pixels) {
        int best = 0;
        for (int p : pixels) best = Math.max(best, light(p));
        long r = 0, g = 0, b = 0, n = 0;
        for (int p : pixels) {
            if (light(p) < best - 32) continue;
            r += (p >> 16) & 0xFF;
            g += (p >> 8) & 0xFF;
            b += p & 0xFF;
            n++;
        }
        return n == 0 ? 0xFFFFFFFF : 0xFF000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }

    private static int light(int p) {
        return Math.max((p >> 16) & 0xFF, Math.max((p >> 8) & 0xFF, p & 0xFF));
    }
}
