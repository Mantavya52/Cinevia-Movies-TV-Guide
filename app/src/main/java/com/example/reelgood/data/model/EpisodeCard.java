package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A row in Watch Next: a tracked show and its next (or upcoming) episode. */
public final class EpisodeCard {

    public final MediaItem show;
    public final EpisodeInfo episode;
    /** Where to watch it, preferring the user's services; null when unknown. */
    @Nullable
    public final StreamingService service;

    public EpisodeCard(@NonNull MediaItem show, @NonNull EpisodeInfo episode,
                       @Nullable StreamingService service) {
        this.show = show;
        this.episode = episode;
        this.service = service;
    }
}
