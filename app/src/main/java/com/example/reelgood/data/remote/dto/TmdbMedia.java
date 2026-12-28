package com.example.reelgood.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/**
 * A movie or TV show as TMDB returns it in lists, search results and a person's credits.
 * Movies use {@code title} / {@code release_date}, TV shows use {@code name} / {@code first_air_date}.
 */
public final class TmdbMedia {

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("name")
    private String name;

    /** "movie", "tv" or "person"; only set by mixed endpoints (trending/all, search/multi, credits). */
    @SerializedName("media_type")
    private String mediaType;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("overview")
    private String overview;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("first_air_date")
    private String firstAirDate;

    @SerializedName("genre_ids")
    private List<Integer> genreIds;

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("vote_count")
    private int voteCount;

    @SerializedName("popularity")
    private double popularity;

    /** Role in a person's cast credits. */
    @SerializedName("character")
    private String character;

    /** Job in a person's crew credits ("Director", ...). */
    @SerializedName("job")
    private String job;

    public int getId() {
        return id;
    }

    @Nullable
    public String getTitle() {
        return title;
    }

    @Nullable
    public String getName() {
        return name;
    }

    @Nullable
    public String getMediaType() {
        return mediaType;
    }

    @Nullable
    public String getPosterPath() {
        return posterPath;
    }

    @Nullable
    public String getBackdropPath() {
        return backdropPath;
    }

    @Nullable
    public String getOverview() {
        return overview;
    }

    @Nullable
    public String getReleaseDate() {
        return releaseDate;
    }

    @Nullable
    public String getFirstAirDate() {
        return firstAirDate;
    }

    @NonNull
    public List<Integer> getGenreIds() {
        return genreIds != null ? genreIds : Collections.emptyList();
    }

    public double getVoteAverage() {
        return voteAverage;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public double getPopularity() {
        return popularity;
    }

    @Nullable
    public String getCharacter() {
        return character;
    }

    @Nullable
    public String getJob() {
        return job;
    }
}
