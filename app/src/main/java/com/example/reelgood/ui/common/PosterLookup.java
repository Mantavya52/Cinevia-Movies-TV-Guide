package com.example.reelgood.ui.common;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;

import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.StreamingService;

/** Finds the extra a poster card shows after it appears: its service badge. */
public interface PosterLookup {

    /**
     * Passes the service to show for {@code item} to {@code onFound} on the main thread,
     * possibly right away. Not called when there is nothing to show.
     */
    void findService(@NonNull MediaItem item, @NonNull Consumer<StreamingService> onFound);
}
