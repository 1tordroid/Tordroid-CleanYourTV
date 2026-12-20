package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.View;
import java.io.File;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Tordroid-CleanYourTV: slow motion laid over a line-art wallpaper. The picture itself is never changed; this view
 * sits above it and brightens parts of its own lines. A theme switches it on per picture in config.json:
 *
 * <pre>"live_art": {"night.jpg": {"pulse": [x0, y0, x1, y1], "hearts": [[x, y, r]], "sun": [x, y, rIn, rOut],
 *     "moon": [x, y, r], "stars": true, "birds": "high" or "low"}}</pre>
 *
 * x and r are thousandths of the picture's width, y of its height. pulse: a light runs along the lines in that box.
 * hearts: those spots beat. sun: the rays between the two radii, above the centre, sway. moon: that spot glows.
 */
final class LiveArt extends View {
    /** The lines are worked out on a picture this wide: enough for a glow, a quarter of a Full HD decode. */
    static final int WORK = 960;
    private static final float PULSE_S = 3.5f, BEAT_S = 1.2f, SWAY_S = 3.5f, BIRDS_S = 24f, FLIGHT_S = 12f;
    private static final int FRAME_MS = 33;

    /** One picture's prepared layers, in WORK pixels. */
    static final class Scene {
        int height, lineColor;
        Bitmap pulse, patch, rays, moon;
        int pulseX, pulseY, sunX, sunY, patchX, patchY, moonX, moonY;
        Bitmap[] hearts = new Bitmap[0];
        int[] heartX = new int[0], heartY = new int[0];
        boolean stars;
        /** 0 none, 1 high and quick (morning), 2 low and slow (evening). */
        int birds;
    }

    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Path wing = new Path();
    private final float[] starX = new float[45], starY = new float[45], starPhase = new float[45], starSpeed = new float[45];
    /** Animations switched off in the TV's settings: the picture stays still. */
    private final boolean still;
    private Scene scene;
    private boolean running;
    private final long started = SystemClock.uptimeMillis();

    LiveArt(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        still = Settings.Global.getFloat(context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        Random random = new Random(7);
        for (int i = 0; i < starX.length; i++) {
            starX[i] = 10 + random.nextInt(WORK - 20);
            starY[i] = 8 + random.nextInt(320);
            starPhase[i] = random.nextFloat() * 6.28f;
            starSpeed[i] = 1.5f + random.nextFloat() * 2.5f;
        }
    }

    void show(Scene next) {
        scene = next;
        invalidate();
    }

    void setRunning(boolean on) {
        running = on;
        if (on) invalidate();
    }

    /** Two quick thumps, then rest: 0 to 1. */
    static float beat(float seconds) {
        double first = Math.max(0, Math.sin(2 * Math.PI * seconds / BEAT_S));
        double second = Math.max(0, Math.sin(2 * Math.PI * (seconds - 0.22f) / BEAT_S));
        return (float) Math.min(1, Math.pow(first, 6) + 0.6 * Math.pow(second, 6));
    }

    /** Where the running light is: it enters before the box's left edge and leaves past its right one. */
    static float pulseCentre(float seconds, int left, int width) {
        float part = (seconds % PULSE_S) / PULSE_S;
        return left - 40 + part * (width + 80);
    }

    /** A thousandth of the picture, as WORK pixels. */
    static int px(int thousandths, int size) {
        return Math.round(thousandths * size / 1000f);
    }

    @Override protected void onDraw(Canvas canvas) {
        Scene s = scene;
        if (s == null || still) return;
        float t = (SystemClock.uptimeMillis() - started) / 1000f;
        canvas.save();
        float scale = getWidth() / (float) WORK;
        canvas.scale(scale, scale);
        paint.setStyle(Paint.Style.FILL);
        if (s.rays != null) {
            paint.setAlpha(255);
            canvas.drawBitmap(s.patch, s.patchX, s.patchY, paint);
            canvas.save();
            canvas.rotate((float) (9 * Math.sin(2 * Math.PI * t / SWAY_S)), s.sunX, s.sunY);
            canvas.drawBitmap(s.rays, s.patchX, s.patchY, paint);
            canvas.restore();
        }
        if (s.pulse != null) {
            float centre = pulseCentre(t, s.pulseX, s.pulse.getWidth());
            paint.setAlpha(70);
            // Five nested strips, each a little narrower: the light fades towards its edges without an offscreen layer.
            for (int half = 60; half >= 16; half -= 11) {
                canvas.save();
                canvas.clipRect(centre - half, s.pulseY, centre + half, s.pulseY + s.pulse.getHeight());
                canvas.drawBitmap(s.pulse, s.pulseX, s.pulseY, paint);
                canvas.restore();
            }
        }
        int thump = Math.round(255 * beat(t));
        if (thump > 0) {
            paint.setAlpha(thump);
            for (int i = 0; i < s.hearts.length; i++) canvas.drawBitmap(s.hearts[i], s.heartX[i], s.heartY[i], paint);
        }
        if (s.moon != null) {
            paint.setAlpha((int) (255 * (0.45 + 0.35 * Math.sin(2 * Math.PI * t / 5))));
            canvas.drawBitmap(s.moon, s.moonX, s.moonY, paint);
        }
        if (s.stars) drawSky(canvas, t);
        if (s.birds != 0) drawBirds(canvas, t, s);
        canvas.restore();
        if (running) postInvalidateDelayed(FRAME_MS);
    }

    private void drawSky(Canvas canvas, float t) {
        paint.setColor(0xFFEBEBE1);
        for (int i = 0; i < starX.length; i++) {
            double glint = Math.max(0, Math.sin(t * starSpeed[i] + starPhase[i]));
            paint.setAlpha((int) (140 * glint * glint * glint));
            canvas.drawCircle(starX[i], starY[i], 0.9f, paint);
        }
        float part = (t % 20f - 2.5f) / 0.9f;   // one shooting star every 20 s
        if (part <= 0 || part >= 1) return;
        float x = 180 + part * 230, y = 30 + part * 85;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f);
        for (int k = 0; k < 14; k++) {
            paint.setAlpha((int) (235 * (1 - k / 14f) * Math.sin(part * Math.PI)));
            canvas.drawLine(x - k * 3.2f, y - k * 1.18f, x - (k + 1) * 3.2f, y - (k + 1) * 1.18f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawBirds(Canvas canvas, float t, Scene s) {
        float part = (t % BIRDS_S) / FLIGHT_S;
        if (part >= 1) return;   // out of sight until the next pass
        boolean low = s.birds == 2;
        float slow = low ? 0.6f : 1f;
        float x = WORK + 30 - part * 430 * slow;
        float y = (low ? 96 : 62) + 6 * (float) Math.sin(t * 1.3) + part * (low ? 18 : -18);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(s.lineColor);
        paint.setAlpha((int) (255 * Math.min(1, Math.min(part, 1 - part) * 8)));
        bird(canvas, x, y, 13, t * 9 * slow);
        bird(canvas, x + 36, y + 16 + 3 * (float) Math.sin(t * 1.7), 9, t * 10 * slow + 1);
        paint.setStyle(Paint.Style.FILL);
    }

    private void bird(Canvas canvas, float x, float y, float span, float flap) {
        float tip = -span * 0.55f * (float) Math.sin(flap);
        wing.rewind();
        wing.moveTo(x - span, y + tip);
        wing.quadTo(x - span * 0.5f, y + tip * 0.6f - span * 0.3f, x, y);
        wing.quadTo(x + span * 0.5f, y + tip * 0.6f - span * 0.3f, x + span, y + tip);
        canvas.drawPath(wing, paint);
    }

    // ---- Preparing a picture (off the UI thread) -----------------------------------------------------------------

    /**
     * The layers for one picture, or null when it has no "live_art" entry, cannot be read, or is not the screen's
     * shape (centre-cropping would move every spot the theme named).
     */
    static Scene prepare(File file, String liveArt, int screenWidth, int screenHeight) {
        try {
            JSONObject spec = new JSONObject(liveArt).optJSONObject(file.getName());
            if (spec == null) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), options);
            int w = options.outWidth, h = options.outHeight;
            if (w < WORK || h <= 0 || Math.abs(w * (long) screenHeight - h * (long) screenWidth) > w * (long) screenHeight / 100) return null;
            options.inJustDecodeBounds = false;
            options.inSampleSize = Math.max(1, Integer.highestOneBit(w / WORK));
            Bitmap decoded = BitmapFactory.decodeFile(file.getPath(), options);
            if (decoded == null) return null;
            int height = Math.round(WORK * (float) h / w);
            Bitmap small = Bitmap.createScaledBitmap(decoded, WORK, height, true);
            if (small != decoded) decoded.recycle();
            int[] picture = new int[WORK * height];
            small.getPixels(picture, 0, WORK, 0, 0, WORK, height);
            small.recycle();
            return build(picture, height, spec);
        } catch (Exception | OutOfMemoryError failure) {
            return null;
        }
    }

    private static Scene build(int[] picture, int height, JSONObject spec) {
        Scene scene = new Scene();
        scene.height = height;
        scene.stars = spec.optBoolean("stars");
        String birds = spec.optString("birds");
        scene.birds = "high".equals(birds) ? 1 : "low".equals(birds) ? 2 : 0;
        scene.lineColor = 0xFFFFFFFF;
        int[] sun = numbers(spec.optJSONArray("sun"), 4);
        // The swaying rays: the strokes that lie wholly in the ring above the sun. A neighbour that only passes
        // through the ring (the line the sun sits on, hair, a heart) stays where it is.
        int[] moved = null;
        int mx = 0, my = 0, mw = 0, mh = 0;
        if (sun != null) {
            int sunX = px(sun[0], WORK), sunY = px(sun[1], height), rIn = px(sun[2], WORK), rOut = px(sun[3], WORK);
            int edge = 6, x0 = sunX - rOut - edge, y0 = sunY - rOut - edge, w = 2 * (rOut + edge), h = rOut + 2 * edge;
            Lines lines = Lines.of(picture, height, x0, y0, w, h);
            if (lines != null) {
                Lines.Area ring = (x, y) -> ray(x0 + x - sunX, y0 + y - sunY, rIn, rOut);
                boolean[] loose = lines.loose(ring);
                lines.touchingRays(loose, sunX - x0, sunY - y0, ring);
                int[] flag = new int[w * h], scratch = new int[w * h], rays = new int[w * h], patch = new int[w * h];
                moved = new int[w * h];
                for (int i = 0; i < w * h; i++) flag[i] = loose[i] ? 1000 : 0;
                Lines.box(flag, scratch, moved, w, h, 2);
                for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                    int i = y * w + x;
                    if (moved[i] == 0) continue;
                    patch[i] = lines.background(x, y);
                    if (lines.strength[i] > 0) rays[i] = (Math.min(255, lines.strength[i] * 4) << 24) | (picture[(y0 + y) * WORK + x0 + x] & 0xFFFFFF);
                }
                scene.rays = Bitmap.createBitmap(rays, w, h, Bitmap.Config.ARGB_8888);
                scene.patch = Bitmap.createBitmap(patch, w, h, Bitmap.Config.ARGB_8888);
                scene.patchX = x0; scene.patchY = y0; scene.sunX = sunX; scene.sunY = sunY;
                mx = x0; my = y0; mw = w; mh = h;
            }
        }
        int[] box = numbers(spec.optJSONArray("pulse"), 4);
        if (box != null) {
            int x0 = px(box[0], WORK), y0 = px(box[1], height), w = px(box[2], WORK) - x0, h = px(box[3], height) - y0;
            Lines lines = Lines.of(picture, height, x0, y0, w, h);
            if (lines != null) {
                scene.lineColor = lines.color | 0xFF000000;
                int[] glow = lines.glow();
                // The rays are drawn by their own layer; lighting their resting place would show a ghost.
                if (moved != null) for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                    int gx = x0 + x - mx, gy = y0 + y - my;
                    if (gx >= 0 && gy >= 0 && gx < mw && gy < mh && moved[gy * mw + gx] > 0) glow[y * w + x] = 0;
                }
                scene.pulse = Bitmap.createBitmap(glow, w, h, Bitmap.Config.ARGB_8888);
                scene.pulseX = x0; scene.pulseY = y0;
            }
        }
        JSONArray hearts = spec.optJSONArray("hearts");
        int count = hearts == null ? 0 : Math.min(hearts.length(), 6);
        Bitmap[] made = new Bitmap[count];
        int[] madeX = new int[count], madeY = new int[count];
        int kept = 0;
        for (int n = 0; n < count; n++) {
            Bitmap spot = spot(picture, height, numbers(hearts.optJSONArray(n), 3), madeX, madeY, kept);
            if (spot != null) made[kept++] = spot;
        }
        scene.hearts = java.util.Arrays.copyOf(made, kept);
        scene.heartX = madeX; scene.heartY = madeY;
        int[] at = new int[1], top = new int[1];
        scene.moon = spot(picture, height, numbers(spec.optJSONArray("moon"), 3), at, top, 0);
        scene.moonX = at[0]; scene.moonY = top[0];
        return scene;
    }

    /** A round glow of the lines around one spot; its corner goes into xs[slot], ys[slot]. */
    private static Bitmap spot(int[] picture, int height, int[] circle, int[] xs, int[] ys, int slot) {
        if (circle == null) return null;
        int cx = px(circle[0], WORK), cy = px(circle[1], height), r = px(circle[2], WORK);
        Lines lines = Lines.of(picture, height, cx - r, cy - r, 2 * r, 2 * r);
        if (lines == null) return null;
        int[] glow = lines.glow();
        for (int y = 0; y < 2 * r; y++) for (int x = 0; x < 2 * r; x++) {
            if ((x - r) * (x - r) + (y - r) * (y - r) > r * r) glow[y * 2 * r + x] = 0;
        }
        xs[slot] = cx - r; ys[slot] = cy - r;
        return Bitmap.createBitmap(glow, 2 * r, 2 * r, Bitmap.Config.ARGB_8888);
    }

    /** Whether a point, measured from the sun's centre, is where its rays are: between the radii and above it. */
    static boolean ray(int dx, int dy, int rIn, int rOut) {
        int d2 = dx * dx + dy * dy;
        return d2 > rIn * rIn && d2 < rOut * rOut && dy < -rIn / 2;
    }

    private static int[] numbers(JSONArray array, int count) {
        if (array == null || array.length() != count) return null;
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            out[i] = array.optInt(i, -1);
            if (out[i] < 0 || out[i] > 1000) return null;
        }
        return out;
    }

    /** The drawn lines inside one box of the picture: what is brighter than its own blurred surroundings. */
    static final class Lines {
        private static final int BLUR = 14, EDGE = 12;
        final int w, h;
        /** 0 to 255 per pixel: how far the brightest channel stands above the background. */
        final int[] strength;
        /** The colour of the strongest line pixel. */
        int color = 0xFFFFFF;
        private final int[][] channel = new int[3][], back = new int[3][];
        private final int[] isLine, lineSum;

        private Lines(int w, int h) {
            this.w = w; this.h = h;
            strength = new int[w * h];
            isLine = new int[w * h];
            lineSum = new int[w * h];
        }

        static Lines of(int[] picture, int height, int x0, int y0, int w, int h) {
            if (w <= 0 || h <= 0 || x0 < 0 || y0 < 0 || x0 + w > WORK || y0 + h > height) return null;
            Lines lines = new Lines(w, h);
            int[] blurred = new int[w * h], scratch = new int[w * h];
            int best = 0;
            for (int c = 0; c < 3; c++) {
                int[] plane = lines.channel[c] = new int[w * h];
                for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                    plane[y * w + x] = (picture[(y0 + y) * WORK + x0 + x] >> (16 - 8 * c)) & 0xFF;
                }
                box(plane, scratch, blurred, w, h, BLUR);
                for (int i = 0; i < w * h; i++) lines.strength[i] = Math.max(lines.strength[i], plane[i] - blurred[i]);
            }
            for (int i = 0; i < w * h; i++) {
                if (lines.strength[i] > best) {
                    best = lines.strength[i];
                    lines.color = (lines.channel[0][i] << 16) | (lines.channel[1][i] << 8) | lines.channel[2][i];
                }
                lines.isLine[i] = lines.strength[i] > EDGE ? 1 : 0;
            }
            return lines;
        }

        /** The lines as a light to lay over the picture: a bright core and a soft halo in the line's colour. */
        int[] glow() {
            int[] halo = new int[w * h], scratch = new int[w * h], out = new int[w * h];
            box(strength, scratch, halo, w, h, 4);
            int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
            for (int i = 0; i < w * h; i++) {
                int core = Math.min(255, strength[i] * 2), alpha = Math.max(core, Math.min(200, halo[i] * 2));
                if (alpha < 4) continue;
                int white = core / 2;   // the core leans towards white, the halo keeps the line's colour
                out[i] = (alpha << 24) | ((r + (255 - r) * white / 255) << 16) | ((g + (255 - g) * white / 255) << 8)
                        | (b + (255 - b) * white / 255);
            }
            return out;
        }

        /** How many strokes the last loose() found. */
        int strokes;

        /**
         * Adds the rays that touch a neighbour (a ray drawn against hair) to what loose() found: a piece as short
         * as the loose rays, crossing the same distances from the centre. Only its pixels along the line out of
         * the centre are taken, so the neighbour it touches stays where it is.
         */
        void touchingRays(boolean[] loose, int cx, int cy, Area ring) {
            if (strokes == 0) return;
            double near = Double.MAX_VALUE, far = 0;
            int pixels = 0;
            for (int i = 0; i < w * h; i++) if (loose[i]) {
                double d = Math.hypot(i % w - cx, i / w - cy);
                near = Math.min(near, d); far = Math.max(far, d); pixels++;
            }
            int limit = 2 * pixels / strokes;
            boolean[] ok = new boolean[w * h], seen = new boolean[w * h];
            for (int i = 0; i < w * h; i++) {
                double d = Math.hypot(i % w - cx, i / w - cy);
                ok[i] = isLine[i] == 1 && !loose[i] && d >= near - 1 && d <= far + 1 && ring.has(i % w, i / w);
            }
            int[] stack = new int[w * h];
            for (int start = 0; start < w * h; start++) {
                if (!ok[start] || seen[start]) continue;
                int top = 0, count = 0;
                stack[top++] = start;
                seen[start] = true;
                while (top > count) {
                    int i = stack[count++], x = i % w, y = i / w;
                    for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                        int nx = x + dx, ny = y + dy;
                        if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
                        int n = ny * w + nx;
                        if (ok[n] && !seen[n]) { seen[n] = true; stack[top++] = n; }
                    }
                }
                if (top > limit) continue;
                double[] angle = new double[top];
                double low = Double.MAX_VALUE, high = 0;
                for (int k = 0; k < top; k++) {
                    int dx = stack[k] % w - cx, dy = stack[k] / w - cy;
                    angle[k] = Math.atan2(dy, dx);
                    low = Math.min(low, Math.hypot(dx, dy)); high = Math.max(high, Math.hypot(dx, dy));
                }
                if (high - low < 0.7 * (far - near)) continue;
                java.util.Arrays.sort(angle);
                double ux = Math.cos(angle[top / 2]), uy = Math.sin(angle[top / 2]);
                for (int k = 0; k < top; k++) {
                    int dx = stack[k] % w - cx, dy = stack[k] / w - cy;
                    if (Math.abs(dy * ux - dx * uy) <= 2.5) loose[stack[k]] = true;
                }
            }
        }

        /** A point in this box, as the caller sees it. */
        interface Area { boolean has(int x, int y); }

        /** The line pixels whose whole stroke lies inside the area: a stroke that leaves it is not loose. */
        boolean[] loose(Area area) {
            boolean[] out = new boolean[w * h], seen = new boolean[w * h];
            int[] stack = new int[w * h];
            for (int start = 0; start < w * h; start++) {
                if (isLine[start] == 0 || seen[start]) continue;
                int top = 0, count = 0;
                boolean inside = true;
                stack[top++] = start;
                seen[start] = true;
                while (top > count) {
                    int i = stack[count++], x = i % w, y = i / w;   // the stack doubles as the stroke's pixel list
                    if (!area.has(x, y)) inside = false;
                    for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                        int nx = x + dx, ny = y + dy;
                        if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
                        int n = ny * w + nx;
                        if (isLine[n] == 1 && !seen[n]) { seen[n] = true; stack[top++] = n; }
                    }
                }
                if (inside) {
                    strokes++;
                    for (int k = 0; k < top; k++) out[stack[k]] = true;
                }
            }
            return out;
        }

        /** Within two pixels of a line: where the picture has to be painted over before a line is moved. */
        boolean near(int x, int y) {
            if (back[0] == null) prepareBackground();
            return lineSum[y * w + x] > 0;
        }

        /** The picture at this point with its lines taken out: the mean of the nearby pixels that are not line. */
        int background(int x, int y) {
            if (back[0] == null) prepareBackground();
            int i = y * w + x;
            return 0xFF000000 | (back[0][i] << 16) | (back[1][i] << 8) | back[2][i];
        }

        private void prepareBackground() {
            int[] scratch = new int[w * h], free = new int[w * h], freeMean = new int[w * h], masked = new int[w * h];
            int[] wide = new int[w * h];
            // box() returns means; a mean of 0/1 flags rounds to 0, so the flag is scaled.
            for (int i = 0; i < w * h; i++) wide[i] = isLine[i] * 1000;
            box(wide, scratch, lineSum, w, h, 2);
            for (int i = 0; i < w * h; i++) free[i] = lineSum[i] > 0 ? 0 : 1000;
            box(free, scratch, freeMean, w, h, 6);
            for (int c = 0; c < 3; c++) {
                for (int i = 0; i < w * h; i++) masked[i] = free[i] == 0 ? 0 : channel[c][i] * 1000;
                back[c] = new int[w * h];
                int[] sum = new int[w * h];
                box(masked, scratch, sum, w, h, 6);
                for (int i = 0; i < w * h; i++) back[c][i] = freeMean[i] == 0 ? channel[c][i] : Math.min(255, sum[i] / freeMean[i]);
            }
        }

        /** A box blur: each pixel becomes the mean of the (2r+1) square around it, edges clamped. */
        static void box(int[] src, int[] scratch, int[] dst, int w, int h, int r) {
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int sum = 0, n = 0;
                for (int k = Math.max(0, x - r); k <= Math.min(w - 1, x + r); k++) { sum += src[y * w + k]; n++; }
                scratch[y * w + x] = sum / n;
            }
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int sum = 0, n = 0;
                for (int k = Math.max(0, y - r); k <= Math.min(h - 1, y + r); k++) { sum += scratch[k * w + x]; n++; }
                dst[y * w + x] = sum / n;
            }
        }
    }
}
