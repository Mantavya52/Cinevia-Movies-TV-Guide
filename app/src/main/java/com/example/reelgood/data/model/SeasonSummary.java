package com.example.reelgood.data.model;

import androidx.annotation.Nullable;

/** A TV season as listed on the show's details. */
public final class SeasonSummary {

    public final int number;
    @Nullable
    public final String name;
    public final int episodeCount;
    @Nullable
    public final Integer year;

    public SeasonSummary(int number, @Nullable String name, int episodeCount,
                         @Nullable Integer year) {
        this.number = number;
        this.name = name;
        this.episodeCount = episodeCount;
        this.year = year;
    }
}
