package com.example.reelgood.data.model;

import androidx.annotation.NonNull;

import java.util.List;

/** One page of a long list (browse, search). */
public final class PageResult<T> {

    public final List<T> items;
    public final int page;
    public final int totalPages;

    public PageResult(@NonNull List<T> items, int page, int totalPages) {
        this.items = items;
        this.page = page;
        this.totalPages = totalPages;
    }

    public boolean hasMore() {
        return page < totalPages;
    }
}
