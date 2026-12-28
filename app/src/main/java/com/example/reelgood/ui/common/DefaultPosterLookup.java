package com.example.reelgood.ui.common;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;

import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.data.repository.WatchProviderRepository;

/**
 * Poster extras for every screen: badges for the user's current country and services
 * (read on each call, so a change in Settings applies right away).
 */
public final class DefaultPosterLookup implements PosterLookup {

    private static final DefaultPosterLookup INSTANCE = new DefaultPosterLookup();

    private DefaultPosterLookup() {
    }

    @NonNull
    public static PosterLookup get() {
        return INSTANCE;
    }

    @Override
    public void findService(@NonNull MediaItem item, @NonNull Consumer<StreamingService> onFound) {
        SelectionRepository selection = SelectionRepository.getInstance();
        WatchProviderRepository.getInstance().findService(item, selection.getRegion(),
                selection.getServices(), onFound);
    }
}
