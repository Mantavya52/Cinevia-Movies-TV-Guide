package com.example.reelgood.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** An entry of TMDB's popular people list. */
public final class TmdbPerson {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("profile_path")
    private String profilePath;

    /** "Acting", "Directing", "Writing", ... */
    @SerializedName("known_for_department")
    private String knownForDepartment;

    @SerializedName("known_for")
    private List<TmdbMedia> knownFor;

    public int getId() {
        return id;
    }

    @Nullable
    public String getName() {
        return name;
    }

    @Nullable
    public String getProfilePath() {
        return profilePath;
    }

    @Nullable
    public String getKnownForDepartment() {
        return knownForDepartment;
    }

    @NonNull
    public List<TmdbMedia> getKnownFor() {
        return knownFor != null ? knownFor : Collections.emptyList();
    }
}
