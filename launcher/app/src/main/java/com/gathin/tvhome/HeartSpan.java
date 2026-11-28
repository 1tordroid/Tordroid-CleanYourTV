package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.text.style.ReplacementSpan;

/**
 * Tordroid-CleanYourTV: the pink heart after the owner's line, drawn as a shape so it looks the same on every TV
 * and needs no emoji font. Sized from the text (about two thirds of the font size) and raised to sit beside the
 * capitals, as on the family theme's wallpapers; it keeps the line's soft shadow.
 */
final class HeartSpan extends ReplacementSpan {
    private final int color;
    private final Path path = new Path();

    HeartSpan(int color) {
        this.color = color;
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        if (fm != null) {
            Paint.FontMetricsInt real = paint.getFontMetricsInt();
            fm.ascent = real.ascent;
            fm.descent = real.descent;
            fm.top = real.top;
            fm.bottom = real.bottom;
        }
        return Math.round(paint.getTextSize() * 0.74f);
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom,
                     Paint paint) {
        float size = paint.getTextSize();
        float h = size * 0.62f;
        float w = h * 1.1f;
        float left = x + size * 0.04f;
        float cy = y - size * 0.6f;
        float topY = cy - h / 2f;
        // Two lobes and a point, as cubic curves (the classic heart outline).
        path.reset();
        path.moveTo(left + w / 2f, topY + h);
        path.cubicTo(left - w * 0.1f, topY + h * 0.55f, left + w * 0.02f, topY - h * 0.05f, left + w * 0.27f, topY);
        path.cubicTo(left + w * 0.4f, topY, left + w * 0.48f, topY + h * 0.1f, left + w / 2f, topY + h * 0.2f);
        path.cubicTo(left + w * 0.52f, topY + h * 0.1f, left + w * 0.6f, topY, left + w * 0.73f, topY);
        path.cubicTo(left + w * 0.98f, topY - h * 0.05f, left + w * 1.1f, topY + h * 0.55f, left + w / 2f, topY + h);
        path.close();
        int was = paint.getColor();
        Paint.Style style = paint.getStyle();
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(path, paint);
        paint.setColor(was);
        paint.setStyle(style);
    }
}
