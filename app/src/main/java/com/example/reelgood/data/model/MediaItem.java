package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A movie or TV show as shown on a poster card. */
public final class MediaItem {

    private final int tmdbId;
    private final boolean tvShow;
    private final String title;
    @Nullable
    private final String posterPath;
    @Nullable
    private final Integer score;
    @Nullable
    private final Integer year;

    public MediaItem(int tmdbId,
                     boolean tvShow,
                     @NonNull String title,
                     @Nullable String posterPath,
                     @Nullable Integer score) {
        this(tmdbId, tvShow, title, posterPath, score, null);
    }

    public MediaItem(int tmdbId,
                     boolean tvShow,
                     @NonNull String title,
                     @Nullable String posterPath,
                     @Nullable Integer score,
                     @Nullable Integer year) {
        this.tmdbId = tmdbId;
        this.tvShow = tvShow;
        this.title = title;
        this.posterPath = posterPath;
        this.score = score;
        this.year = year;
    }

    /** Key for a title without building an item ("movie:603", "tv:1399"). */
    @NonNull
    public static String keyOf(boolean tvShow, int tmdbId) {
        return (tvShow ? "tv:" : "movie:") + tmdbId;
    }

    /** Unique across movies and shows ("movie:603", "tv:1399"); TMDB ids alone are not. */
    @NonNull
    public String getKey() {
        return keyOf(tvShow, tmdbId);
    }

    public int getTmdbId() {
        return tmdbId;
    }

    /** True for TV shows (they get a small "TV" tag on the poster). */
    public boolean isTvShow() {
        return tvShow;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    /** TMDB poster path ("/abc.jpg"); turn it into a URL with TmdbImages. Null if none. */
    @Nullable
    public String getPosterPath() {
        return posterPath;
    }

    /** Score out of 100 (from TMDB user ratings), or null when nobody has rated it yet. */
    @Nullable
    public Integer getScore() {
        return score;
    }

    /** Release year (first air year for shows), or null when unknown. */
    @Nullable
    public Integer getYear() {
        return year;
    }
}
