package com.example.reelgood.ui.common;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/** Asks for the next page when the list is scrolled near its end. */
public final class EndlessScrollListener extends RecyclerView.OnScrollListener {

    /** Load more when this many items or fewer are left below the screen. */
    private static final int THRESHOLD = 8;

    private final Runnable loadMore;

    public EndlessScrollListener(@NonNull Runnable loadMore) {
        this.loadMore = loadMore;
    }

    @Override
    public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
        if (dy <= 0 || !(recyclerView.getLayoutManager() instanceof LinearLayoutManager)) {
            return;
        }
        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
        int last = layoutManager.findLastVisibleItemPosition();
        if (last >= layoutManager.getItemCount() - THRESHOLD) {
            loadMore.run();
        }
    }
}
