package com.example.reelgood.data.remote.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** One season of a TV show with its episodes (tv/{id}/season/{n}). */
public final class TmdbSeason {

    @SerializedName("season_number")
    private int seasonNumber;

    @SerializedName("episodes")
    private List<TmdbDetails.Episode> episodes;

    public int getSeasonNumber() {
        return seasonNumber;
    }

    @NonNull
    public List<TmdbDetails.Episode> getEpisodes() {
        return episodes != null ? episodes : Collections.emptyList();
    }
}
