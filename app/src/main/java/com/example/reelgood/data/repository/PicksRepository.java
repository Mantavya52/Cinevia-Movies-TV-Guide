package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;

import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.PageResult;
import com.example.reelgood.data.model.SortOption;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Titles on the user's services for Reelgood Roulette and Search Party. */
public final class PicksRepository {

    /** Roulette picks from the most popular pages only, so results are recognisable. */
    private static final int ROULETTE_MAX_PAGE = 15;
    private static final int DECK_PAGES = 2;

    private static PicksRepository instance;

    private final BrowseRepository browse;
    private final Random random = new Random();

    private PicksRepository() {
        browse = BrowseRepository.getInstance();
    }

    @NonNull
    public static synchronized PicksRepository getInstance() {
        if (instance == null) {
            instance = new PicksRepository();
        }
        return instance;
    }

    /**
     * One random title on the user's services. Skips titles in {@code exclude} (keys) when it can.
     * Fails with an IOException when nothing matches the filters.
     */
    public void spin(@NonNull BrowseQuery.Scope scope, @NonNull FilterState filters,
                     @NonNull Collection<Integer> providerIds, @NonNull String region,
                     @NonNull Set<String> exclude, @NonNull LoadCallback<MediaItem> callback) {
        TmdbTasks.run(() -> {
            BrowseQuery query = TmdbQueries.onServices(scope, providerIds, region);
            PageResult<MediaItem> first = browse.fetchPage(query, SortOption.DEFAULT, filters, 1);
            if (first.items.isEmpty()) {
                throw new NoMatchException();
            }
            int pages = Math.min(first.totalPages, ROULETTE_MAX_PAGE);
            int page = 1 + random.nextInt(Math.max(1, pages));
            List<MediaItem> items = page == 1 ? first.items
                    : browse.fetchPage(query, SortOption.DEFAULT, filters, page).items;
            if (items.isEmpty()) {
                items = first.items;
            }
            List<MediaItem> fresh = new ArrayList<>();
            for (MediaItem item : items) {
                if (!exclude.contains(item.getKey())) {
                    fresh.add(item);
                }
            }
            List<MediaItem> pool = fresh.isEmpty() ? items : fresh;
            return pool.get(random.nextInt(pool.size()));
        }, callback);
    }

    /** The cards everyone swipes through in Search Party (same order for every player). */
    public void loadDeck(@NonNull BrowseQuery.Scope scope, @NonNull SortOption sort,
                         @NonNull FilterState filters, @NonNull Collection<Integer> providerIds,
                         @NonNull String region, @NonNull LoadCallback<List<MediaItem>> callback) {
        TmdbTasks.run(() -> {
            BrowseQuery query = TmdbQueries.onServices(scope, providerIds, region);
            List<MediaItem> deck = new ArrayList<>();
            for (int page = 1; page <= DECK_PAGES; page++) {
                PageResult<MediaItem> result = browse.fetchPage(query, sort, filters, page);
                deck.addAll(result.items);
                if (!result.hasMore()) {
                    break;
                }
            }
            if (sort == SortOption.DEFAULT) {
                // Default order is a fresh shuffle of popular titles for each party.
                Collections.shuffle(deck, random);
            }
            return deck;
        }, callback);
    }

    /** Nothing on the user's services matches the filters. */
    public static final class NoMatchException extends IOException {
        NoMatchException() {
            super("No titles match");
        }
    }
}
