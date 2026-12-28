package com.example.reelgood.ui.common;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.MediaItem;

/** Passes a title between screens as plain extras (MediaItem itself isn't parcelable). */
public final class ItemExtras {

    private static final String ID = "item_id";
    private static final String TV = "item_tv";
    private static final String TITLE = "item_title";
    private static final String POSTER = "item_poster";
    private static final String SCORE = "item_score";
    private static final String YEAR = "item_year";

    private ItemExtras() {
    }

    public static void put(@NonNull Intent intent, @NonNull MediaItem item) {
        intent.putExtra(ID, item.getTmdbId());
        intent.putExtra(TV, item.isTvShow());
        intent.putExtra(TITLE, item.getTitle());
        intent.putExtra(POSTER, item.getPosterPath());
        if (item.getScore() != null) {
            intent.putExtra(SCORE, (int) item.getScore());
        }
        if (item.getYear() != null) {
            intent.putExtra(YEAR, (int) item.getYear());
        }
    }

    /** The title in {@code extras}, or null when there is none. */
    @Nullable
    public static MediaItem get(@Nullable Bundle extras) {
        if (extras == null || !extras.containsKey(ID)) {
            return null;
        }
        String title = extras.getString(TITLE);
        return new MediaItem(extras.getInt(ID), extras.getBoolean(TV),
                title == null ? "" : title, extras.getString(POSTER),
                extras.containsKey(SCORE) ? extras.getInt(SCORE) : null,
                extras.containsKey(YEAR) ? extras.getInt(YEAR) : null);
    }
}
