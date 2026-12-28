package com.example.reelgood.data.remote.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** One page of a TMDB list response (trending, discover, popular people, ...). */
public final class TmdbPage<T> {

    @SerializedName("page")
    private int page;

    @SerializedName("total_pages")
    private int totalPages;

    @SerializedName("results")
    private List<T> results;

    public int getPage() {
        return page;
    }

    public int getTotalPages() {
        return totalPages;
    }

    @NonNull
    public List<T> getResults() {
        return results != null ? results : Collections.emptyList();
    }
}
