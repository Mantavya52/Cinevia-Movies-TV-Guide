package com.example.reelgood.data.model;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

/** A curated group of titles ("Best Sci-Fi", "Female Directors", ...). */
public final class MediaCollection {

    private final String id;
    private final String name;
    @ColorInt
    private final int tint;

    public MediaCollection(@NonNull String id, @NonNull String name, @ColorInt int tint) {
        this.id = id;
        this.name = name;
        this.tint = tint;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    /** Card colour (the reference app tints the collection artwork with it). */
    @ColorInt
    public int getTint() {
        return tint;
    }
}
