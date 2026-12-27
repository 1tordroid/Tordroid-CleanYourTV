package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/**
 * Tordroid-CleanYourTV: the heartbeat of the family drawing as one line across the free part of Home, in the focused
 * app's colour (a theme's {@code pulse_line}). It stands still: it is drawn again only when the colour changes.
 */
final class PulseLine extends Drawable {
    /** x, y in a screen of 1920 by 1080. */
    private static final int[] POINTS = {700, 420, 960, 420, 982, 394, 1004, 420, 1044, 420, 1072, 230, 1112, 530,
            1146, 390, 1164, 420, 1330, 420, 1352, 394, 1374, 420, 1414, 420, 1442, 230, 1482, 530, 1516, 390,
            1534, 420, 1920, 420};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final boolean mirrored;

    PulseLine(boolean mirrored) {
        this.mirrored = mirrored;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    void setColor(int color) {
        // Lighter than the glow behind it, or a red line is lost on red.
        int opaque = 0xFF000000 | light(color >> 16) << 16 | light(color >> 8) << 8 | light(color);
        if (paint.getColor() == opaque) return;
        paint.setColor(opaque);
        invalidateSelf();
    }

    static int light(int channel) {
        int value = channel & 0xFF;
        return value + (255 - value) * 55 / 100;
    }

    @Override
    protected void onBoundsChange(android.graphics.Rect b) {
        path.rewind();
        for (int i = 0; i < POINTS.length; i += 2) {
            int from = mirrored ? 1920 - POINTS[i] : POINTS[i];
            float x = b.left + from * b.width() / 1920f, y = b.top + POINTS[i + 1] * b.height() / 1080f;
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        paint.setStrokeWidth(5 * b.height() / 1080f);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawPath(path, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
