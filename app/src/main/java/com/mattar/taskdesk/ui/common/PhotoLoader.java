package com.mattar.taskdesk.ui.common;

import android.graphics.Bitmap;
import android.util.LruCache;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads stored photos into ImageViews without blocking the UI thread, and keeps recently
 * used bitmaps in memory so scrolling back through the list is instant.
 */
public final class PhotoLoader {

    private static final ExecutorService decoder = Executors.newSingleThreadExecutor();
    private static final LruCache<String, Bitmap> memory =
            new LruCache<String, Bitmap>((int) Math.min(Runtime.getRuntime().maxMemory() / 8, 16L << 20)) {
                @Override
                protected int sizeOf(String key, Bitmap bitmap) {
                    return bitmap.getAllocationByteCount();
                }
            };

    private PhotoLoader() {}

    /**
     * Shows the photo at {@code path} in {@code target}, or the placeholder when there is none.
     * Safe for recycled list rows: a late result is dropped if the view now shows another path.
     */
    public static void into(ImageView target, @Nullable String path, int edgePx,
                            @DrawableRes int placeholder) {
        String key = path == null ? null : path + "@" + edgePx;
        target.setTag(key);

        Bitmap hit = key == null ? null : memory.get(key);
        if (hit != null) {
            showBitmap(target, hit);
            return;
        }
        showPlaceholder(target, placeholder);
        if (key == null) return;

        decoder.execute(() -> {
            Bitmap bitmap = PhotoStore.decode(path, edgePx);
            if (bitmap == null) return;
            memory.put(key, bitmap);
            target.post(() -> {
                if (key.equals(target.getTag())) showBitmap(target, bitmap);
            });
        });
    }

    private static void showBitmap(ImageView view, Bitmap bitmap) {
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setImageBitmap(bitmap);
    }

    private static void showPlaceholder(ImageView view, @DrawableRes int placeholder) {
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        if (placeholder == 0) view.setImageDrawable(null);
        else view.setImageResource(placeholder);
    }
}
