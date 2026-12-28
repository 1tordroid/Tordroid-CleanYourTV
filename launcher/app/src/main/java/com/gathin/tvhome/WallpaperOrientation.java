package com.gathin.tvhome;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.ExifInterface;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * BitmapFactory ignores a JPEG's EXIF orientation, so a phone photo saved sideways with a "rotate 90" tag shows
 * sideways on the TV while the phone shows it upright. This reads the tag and turns the decoded picture to match.
 */
final class WallpaperOrientation {
    private WallpaperOrientation() {
    }

    /** Clockwise degrees (0, 90, 180 or 270) the picture needs to stand upright; 0 when unknown or unreadable. */
    static int degrees(File file) {
        // Not ExifInterface(path): that one asks the TV's media service first, which kept Home waiting for up to 2.6 s
        // after a restart (Xiaomi TV X Pro 43).
        try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
            int orientation = new ExifInterface(in)
                    .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            return degrees(orientation);
        } catch (Exception | OutOfMemoryError ignored) {
            return 0;
        }
    }

    static int degrees(int exifOrientation) {
        switch (exifOrientation) {
            case 6: return 90;    // ORIENTATION_ROTATE_90
            case 3: return 180;   // ORIENTATION_ROTATE_180
            case 8: return 270;   // ORIENTATION_ROTATE_270
            default: return 0;    // mirrored variants are rare in photos and left as they are
        }
    }

    static boolean sideways(int degrees) {
        return degrees == 90 || degrees == 270;
    }

    /** The picture turned by {@code degrees}; the original is recycled when a new one is made. */
    static Bitmap apply(Bitmap bitmap, int degrees) {
        if (bitmap == null || degrees == 0) return bitmap;
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        Bitmap turned = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (turned != bitmap) bitmap.recycle();
        return turned;
    }
}
