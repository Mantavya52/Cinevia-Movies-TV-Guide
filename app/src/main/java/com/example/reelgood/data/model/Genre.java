package com.example.reelgood.data.model;

import androidx.annotation.NonNull;

/** A TMDB genre of one title ("Family", id 10751). */
public final class Genre {

    public final int id;
    public final String name;

    public Genre(int id, @NonNull String name) {
        this.id = id;
        this.name = name;
    }
}
