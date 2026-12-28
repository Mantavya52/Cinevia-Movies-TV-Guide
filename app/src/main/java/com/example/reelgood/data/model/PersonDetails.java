package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/** An actor's or director's page. */
public final class PersonDetails {

    public final int id;
    public final String name;
    @Nullable
    public final String profilePath;
    @Nullable
    public final String department;
    @Nullable
    public final String birthday;
    @Nullable
    public final String deathday;
    @Nullable
    public final String placeOfBirth;
    @Nullable
    public final String biography;
    /** Their most widely rated work, movies and shows mixed. */
    public final List<MediaItem> knownFor;
    public final List<MediaItem> movies;
    public final List<MediaItem> shows;

    public PersonDetails(int id, @NonNull String name, @Nullable String profilePath,
                         @Nullable String department, @Nullable String birthday,
                         @Nullable String deathday, @Nullable String placeOfBirth,
                         @Nullable String biography, @NonNull List<MediaItem> knownFor,
                         @NonNull List<MediaItem> movies, @NonNull List<MediaItem> shows) {
        this.id = id;
        this.name = name;
        this.profilePath = profilePath;
        this.department = department;
        this.birthday = birthday;
        this.deathday = deathday;
        this.placeOfBirth = placeOfBirth;
        this.biography = biography;
        this.knownFor = knownFor;
        this.movies = movies;
        this.shows = shows;
    }
}
