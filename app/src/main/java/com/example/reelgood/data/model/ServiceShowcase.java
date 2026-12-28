package com.example.reelgood.data.model;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

/** "Browse by Service" entry: one of the user's services and some of its titles. */
public final class ServiceShowcase {

    private final StreamingService service;
    private final List<MediaItem> items;

    public ServiceShowcase(@NonNull StreamingService service, @NonNull List<MediaItem> items) {
        this.service = service;
        this.items = Collections.unmodifiableList(items);
    }

    @NonNull
    public StreamingService getService() {
        return service;
    }

    /** Empty while the titles are loading. */
    @NonNull
    public List<MediaItem> getItems() {
        return items;
    }
}
