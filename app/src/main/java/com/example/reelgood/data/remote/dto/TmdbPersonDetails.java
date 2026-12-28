package com.example.reelgood.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** A person's profile with their movie and TV credits (person/{id}?append_to_response=combined_credits). */
public final class TmdbPersonDetails {

    @SerializedName("id")
    private int id;
    @SerializedName("name")
    private String name;
    @SerializedName("biography")
    private String biography;
    @SerializedName("birthday")
    private String birthday;
    @SerializedName("deathday")
    private String deathday;
    @SerializedName("place_of_birth")
    private String placeOfBirth;
    @SerializedName("profile_path")
    private String profilePath;
    @SerializedName("known_for_department")
    private String knownForDepartment;
    @SerializedName("combined_credits")
    private Credits combinedCredits;

    public int getId() {
        return id;
    }

    @Nullable
    public String getName() {
        return name;
    }

    @Nullable
    public String getBiography() {
        return biography;
    }

    @Nullable
    public String getBirthday() {
        return birthday;
    }

    @Nullable
    public String getDeathday() {
        return deathday;
    }

    @Nullable
    public String getPlaceOfBirth() {
        return placeOfBirth;
    }

    @Nullable
    public String getProfilePath() {
        return profilePath;
    }

    @Nullable
    public String getKnownForDepartment() {
        return knownForDepartment;
    }

    /** Roles they played; each item's media_type says movie or tv. */
    @NonNull
    public List<TmdbMedia> getCast() {
        return combinedCredits != null && combinedCredits.cast != null
                ? combinedCredits.cast : Collections.emptyList();
    }

    /** Jobs behind the camera; each item's media_type says movie or tv. */
    @NonNull
    public List<TmdbMedia> getCrew() {
        return combinedCredits != null && combinedCredits.crew != null
                ? combinedCredits.crew : Collections.emptyList();
    }

    private static final class Credits {
        @SerializedName("cast")
        List<TmdbMedia> cast;
        @SerializedName("crew")
        List<TmdbMedia> crew;
    }
}
