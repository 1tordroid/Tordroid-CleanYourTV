package com.gathin.tvhome;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.view.View;
import android.view.Window;

import java.lang.ref.WeakReference;

/**
 * Tordroid-CleanYourTV: a picture of Home as it last looked. HomeRedirectService lays it over the screen from a
 * Home press until Home itself is back in front, so Google TV's home, which Android starts first on sets where
 * it outranks every other launcher, is not seen on the way.
 *
 * Taken when Home leaves the front, with PixelCopy, because the wallpaper is a hardware bitmap that a software
 * canvas cannot draw. Held at no more than 1280 pixels wide: it is on screen for a moment only.
 */
final class HomeCover {
    private static final int MAX_WIDTH = 1280;
    private static volatile Bitmap picture;
    private static WeakReference<Activity> front = new WeakReference<>(null);

    private HomeCover() {
    }

    /** The last picture of Home, or null before Home was ever left. Never recycled: a cover may be showing it. */
    static Bitmap picture() {
        return picture;
    }

    /** Home is in front (onResume): the window to copy when Home is pressed on Home itself. */
    static void front(Activity home) {
        front = new WeakReference<>(home);
    }

    /** Home pressed while Home is in front: take the picture now, then run done. Main thread. */
    static void captureFront(Runnable done) {
        Activity home = front.get();
        if (home != null) capture(home, done);
    }

    /** Called first in Home's onPause, while its window still has the frame the owner was looking at. */
    static void capture(Activity home, Runnable done) {
        try {
            Window window = home.getWindow();
            View decor = window == null ? null : window.peekDecorView();
            if (decor == null || decor.getWidth() <= 0 || decor.getHeight() <= 0) return;
            int[] size = size(decor.getWidth(), decor.getHeight());
            Bitmap into = Bitmap.createBitmap(size[0], size[1], Bitmap.Config.ARGB_8888);
            PixelCopy.request(window, into, result -> {
                if (result != PixelCopy.SUCCESS) return;
                picture = into;
                if (done != null) done.run();
            }, new Handler(Looper.getMainLooper()));
        } catch (RuntimeException | OutOfMemoryError ignored) {
            // No picture this time: the previous one stays, or the helper goes without a cover.
        }
    }

    /** The picture's size for a window of this size: the same shape, at most MAX_WIDTH wide. */
    static int[] size(int width, int height) {
        if (width <= MAX_WIDTH) return new int[] {width, height};
        return new int[] {MAX_WIDTH, Math.max(1, Math.round(height * (MAX_WIDTH / (float) width)))};
    }
}
