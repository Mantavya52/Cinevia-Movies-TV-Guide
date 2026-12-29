package com.example.reelgood.data.model;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A streaming service / TV channel (Netflix, Hulu, ...).
 * Until real logos are added, the logo is drawn as a coloured badge using
 * {@link #getBadgeLabel()}, {@link #getBadgeColor()} and {@link #getBadgeTextColor()}.
 */
public final class StreamingService {

    private final String id;
    private final String name;
    @Nullable
    private final String description;
    private final String badgeLabel;
    @ColorInt
    private final int badgeColor;
    @ColorInt
    private final int badgeTextColor;
    private final boolean freeBundle;

    public StreamingService(@NonNull String id,
                            @NonNull String name,
                            @Nullable String description,
                            @NonNull String badgeLabel,
                            @ColorInt int badgeColor,
                            @ColorInt int badgeTextColor,
                            boolean freeBundle) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.badgeLabel = badgeLabel;
        this.badgeColor = badgeColor;
        this.badgeTextColor = badgeTextColor;
        this.freeBundle = freeBundle;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    /** Optional second line (only the "Free Services Bundle" has one). */
    @Nullable
    public String getDescription() {
        return description;
    }

    @NonNull
    public String getBadgeLabel() {
        return badgeLabel;
    }

    @ColorInt
    public int getBadgeColor() {
        return badgeColor;
    }

    @ColorInt
    public int getBadgeTextColor() {
        return badgeTextColor;
    }

    /** The "FREE" bundle uses a magenta gradient badge instead of a flat colour. */
    public boolean isFreeBundle() {
        return freeBundle;
    }
}
