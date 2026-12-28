package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** One TV episode. */
public final class EpisodeInfo {

    public final int season;
    public final int number;
    @Nullable
    public final String name;
    /** "2024-05-31", or null when not announced. */
    @Nullable
    public final String airDate;
    @Nullable
    public final String stillPath;
    @Nullable
    public final String overview;

    public EpisodeInfo(int season, int number, @Nullable String name, @Nullable String airDate,
                       @Nullable String stillPath, @Nullable String overview) {
        this.season = season;
        this.number = number;
        this.name = name;
        this.airDate = airDate;
        this.stillPath = stillPath;
        this.overview = overview;
    }

    /** Key stored in the library's watched set ("2:5" = season 2, episode 5). */
    @NonNull
    public String getKey() {
        return keyOf(season, number);
    }

    @NonNull
    public static String keyOf(int season, int number) {
        return season + ":" + number;
    }

    @Nullable
    public LocalDate getAirLocalDate() {
        return parseDate(airDate);
    }

    /** True once the air date has passed (unknown dates count as not aired). */
    public boolean hasAired() {
        LocalDate date = getAirLocalDate();
        return date != null && !date.isAfter(LocalDate.now());
    }

    @Nullable
    public static LocalDate parseDate(@Nullable String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
