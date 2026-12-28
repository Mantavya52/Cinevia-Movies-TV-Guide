package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** An actor, director or other crew member. */
public final class Person {

    private final int tmdbId;
    private final String name;
    @Nullable
    private final String profilePath;

    public Person(int tmdbId, @NonNull String name, @Nullable String profilePath) {
        this.tmdbId = tmdbId;
        this.name = name;
        this.profilePath = profilePath;
    }

    public int getTmdbId() {
        return tmdbId;
    }

    @NonNull
    public String getName() {
        return name;
    }

    /** TMDB profile photo path; turn it into a URL with TmdbImages. Null shows initials. */
    @Nullable
    public String getProfilePath() {
        return profilePath;
    }
}
