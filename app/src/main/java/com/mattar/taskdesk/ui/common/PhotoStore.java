package com.mattar.taskdesk.ui.common;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/**
 * Keeps task photos in the app's private folder. A Uri from the photo picker stops being
 * readable after a restart, so we save our own resized copy and store its path instead.
 */
public final class PhotoStore {

    private static final String FOLDER = "photos";
    private static final int MAX_EDGE_PX = 1280;
    private static final int JPEG_QUALITY = 85;

    private PhotoStore() {}

    /** Copies the picked image into app storage. Returns the new file path, or null on failure. */
    @WorkerThread
    @Nullable
    public static String importFrom(Context context, Uri source) {
        try {
            int[] size = readSize(context, source);
            if (size == null) return null;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sampleFor(size[0], size[1], MAX_EDGE_PX);
            Bitmap bitmap;
            try (InputStream in = context.getContentResolver().openInputStream(source)) {
                bitmap = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bitmap == null) return null;

            bitmap = uprighted(bitmap, readRotation(context, source));

            File folder = new File(context.getFilesDir(), FOLDER);
            if (!folder.isDirectory() && !folder.mkdirs()) return null;
            File target = new File(folder, UUID.randomUUID() + ".jpg");
            try (OutputStream out = new FileOutputStream(target)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
            } finally {
                bitmap.recycle();
            }
            return target.getAbsolutePath();
        } catch (IOException | SecurityException e) {
            return null;
        }
    }

    /** Decodes a stored photo so its longest edge is close to {@code edgePx}. */
    @Nullable
    public static Bitmap decode(@Nullable String path, int edgePx) {
        if (path == null || !new File(path).isFile()) return null;
        BitmapFactory.Options probe = new BitmapFactory.Options();
        probe.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, probe);
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleFor(probe.outWidth, probe.outHeight, edgePx);
        return BitmapFactory.decodeFile(path, opts);
    }

    /** Deletes a stored photo; does nothing for null. */
    public static void discard(@Nullable String path) {
        if (path == null) return;
        //noinspection ResultOfMethodCallIgnored
        new File(path).delete();
    }

    @Nullable
    private static int[] readSize(Context context, Uri source) throws IOException {
        BitmapFactory.Options probe = new BitmapFactory.Options();
        probe.inJustDecodeBounds = true;
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            BitmapFactory.decodeStream(in, null, probe);
        }
        if (probe.outWidth <= 0 || probe.outHeight <= 0) return null;
        return new int[]{probe.outWidth, probe.outHeight};
    }

    private static int readRotation(Context context, Uri source) {
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            if (in == null) return 0;
            int orientation = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) return 90;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_180) return 180;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_270) return 270;
            return 0;
        } catch (IOException e) {
            return 0;
        }
    }

    private static Bitmap uprighted(Bitmap source, int degrees) {
        if (degrees == 0) return source;
        Matrix m = new Matrix();
        m.postRotate(degrees);
        Bitmap turned = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), m, true);
        if (turned != source) source.recycle();
        return turned;
    }

    /** Largest power of two that still keeps the long edge at or above {@code edgePx}. */
    static int sampleFor(int width, int height, int edgePx) {
        int longEdge = Math.max(width, height);
        int sample = 1;
        while (longEdge / (sample * 2) >= edgePx) sample <<= 1;
        return sample;
    }
}
