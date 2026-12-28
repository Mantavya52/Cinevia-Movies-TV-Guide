package com.example.reelgood.ui.common;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

/**
 * Loads remote images into views with Glide (cached in memory and on disk).
 * Views keep their own background colour, so it shows while an image loads or when there is none.
 */
public final class Images {

    private Images() {
    }

    /** Fades the image in; clears the view when {@code url} is null. */
    public static void load(@NonNull ImageView view, @Nullable String url) {
        if (url == null) {
            clear(view);
            return;
        }
        Glide.with(view)
                .load(url)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(view);
    }

    /** Same as {@link #load}, cropped to a circle. */
    public static void loadCircle(@NonNull ImageView view, @Nullable String url) {
        if (url == null) {
            clear(view);
            return;
        }
        Glide.with(view)
                .load(url)
                .circleCrop()
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(view);
    }

    /** Cancels any pending load and releases the image (call when a card is recycled). */
    public static void clear(@NonNull ImageView view) {
        Glide.with(view).clear(view);
    }
}
