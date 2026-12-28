package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A person in a list row: cast & crew on a title, or a Cast & Crew search result. */
public final class CreditPerson {

    public final int personId;
    public final String name;
    @Nullable
    public final String profilePath;
    /** Second line: the role they played, their job, or what they're known for. */
    @Nullable
    public final String subtitle;

    public CreditPerson(int personId, @NonNull String name, @Nullable String profilePath,
                        @Nullable String subtitle) {
        this.personId = personId;
        this.name = name;
        this.profilePath = profilePath;
        this.subtitle = subtitle;
    }
}
