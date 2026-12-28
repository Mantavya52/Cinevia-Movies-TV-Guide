package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/** Everything the title details screen shows, already mapped from TMDB. */
public final class MediaDetails {

    /** Title, poster, score and year, as on a poster card. */
    public final MediaItem item;
    @Nullable
    public final String overview;
    @Nullable
    public final String backdropPath;
    /** Age rating in the user's country ("PG", "TV-14"). */
    @Nullable
    public final String certification;
    public final List<Genre> genres;
    /** Movie length, or a typical episode length for shows. */
    @Nullable
    public final Integer runtimeMinutes;
    @Nullable
    public final Integer seasonCount;
    public final int voteCount;
    public final double popularity;
    /** Where to watch in the user's country, best options first. */
    public final List<WatchOption> watchOptions;
    /** TMDB page with every option and its link; opened when a service app can't be. */
    @Nullable
    public final String watchLink;
    /** YouTube video id of the trailer. */
    @Nullable
    public final String trailerKey;
    /** Directors and writers first, then the cast in billing order. */
    public final List<CreditPerson> credits;
    public final List<MediaItem> recommendations;
    public final List<SeasonSummary> seasons;
    @Nullable
    public final EpisodeInfo lastEpisode;
    @Nullable
    public final EpisodeInfo nextEpisode;

    public MediaDetails(@NonNull MediaItem item, @Nullable String overview,
                        @Nullable String backdropPath, @Nullable String certification,
                        @NonNull List<Genre> genres, @Nullable Integer runtimeMinutes,
                        @Nullable Integer seasonCount, int voteCount, double popularity,
                        @NonNull List<WatchOption> watchOptions, @Nullable String watchLink,
                        @Nullable String trailerKey, @NonNull List<CreditPerson> credits,
                        @NonNull List<MediaItem> recommendations,
                        @NonNull List<SeasonSummary> seasons, @Nullable EpisodeInfo lastEpisode,
                        @Nullable EpisodeInfo nextEpisode) {
        this.item = item;
        this.overview = overview;
        this.backdropPath = backdropPath;
        this.certification = certification;
        this.genres = genres;
        this.runtimeMinutes = runtimeMinutes;
        this.seasonCount = seasonCount;
        this.voteCount = voteCount;
        this.popularity = popularity;
        this.watchOptions = watchOptions;
        this.watchLink = watchLink;
        this.trailerKey = trailerKey;
        this.credits = credits;
        this.recommendations = recommendations;
        this.seasons = seasons;
        this.lastEpisode = lastEpisode;
        this.nextEpisode = nextEpisode;
    }
}
