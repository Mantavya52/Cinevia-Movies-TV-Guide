package com.example.reelgood.ui.browse;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.PageResult;
import com.example.reelgood.data.model.SortOption;
import com.example.reelgood.data.repository.BrowseRepository;
import com.example.reelgood.data.repository.LibraryRepository;
import com.example.reelgood.data.repository.LoadCallback;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.data.repository.TmdbQueries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * One browse list, page by page, with the chosen sort and filters.
 * TMDB lists are filtered by TMDB where it can; hand-picked and trending lists are filtered
 * here. Titles in the user's library are left out unless Settings says to show them.
 * "All Tracked TV" is the same screen over the user's tracked shows, sorted and filtered here.
 */
public class BrowseViewModel extends ViewModel {

    private static final String TAG = "BrowseViewModel";
    /** When a page adds fewer new titles than this (after filtering), the next one follows. */
    private static final int MIN_NEW_PER_LOAD = 6;
    private static final int MAX_CHAINED_PAGES = 4;

    /** What the list shows right now. */
    public static final class State {
        public final List<MediaItem> items;
        public final boolean loading;
        public final boolean failed;

        State(@NonNull List<MediaItem> items, boolean loading, boolean failed) {
            this.items = items;
            this.loading = loading;
            this.failed = failed;
        }
    }

    private final BrowseRepository repository = BrowseRepository.getInstance();
    private final LibraryRepository library = LibraryRepository.getInstance();
    private final MutableLiveData<State> state = new MutableLiveData<>();
    private final MutableLiveData<Map<String, String>> genrePosters = new MutableLiveData<>();
    @Nullable
    private final BrowseQuery query;
    private final boolean tracked;
    private final Observer<Map<String, LibraryEntry>> libraryObserver = entries -> showTracked();

    private SortOption sort = SortOption.DEFAULT;
    private FilterState filters = FilterState.any();
    private final List<MediaItem> items = new ArrayList<>();
    private final Set<String> keys = new HashSet<>();
    private int page;
    private boolean hasMore = true;
    private boolean loading;
    private boolean failed;
    private int generation;
    private int chained;

    public BrowseViewModel(@NonNull SavedStateHandle handle) {
        tracked = Boolean.TRUE.equals(handle.get(BrowseActivity.EXTRA_TRACKED));
        query = handle.get(BrowseActivity.EXTRA_QUERY);
        if (tracked || query == null) {
            library.getEntries().observeForever(libraryObserver);
        } else {
            loadMore();
            if (showsGenres()) {
                loadGenrePosters();
            }
        }
    }

    /** Poster path of the first title in each genre, by genre card id. */
    @NonNull
    public LiveData<Map<String, String>> getGenrePosters() {
        return genrePosters;
    }

    @NonNull
    public LiveData<State> getState() {
        return state;
    }

    public boolean isSortable() {
        return tracked || query == null || query.isSortable();
    }

    public boolean showsGenres() {
        return !tracked && query != null && query.showsGenres();
    }

    @NonNull
    public BrowseQuery.Scope getScope() {
        return query != null ? query.getScope() : BrowseQuery.Scope.TV;
    }

    @NonNull
    public SortOption getSort() {
        return sort;
    }

    @NonNull
    public FilterState getFilters() {
        return filters;
    }

    public void setSort(@NonNull SortOption option) {
        if (option != sort) {
            sort = option;
            restart();
        }
    }

    public void setFilters(@NonNull FilterState newFilters) {
        filters = newFilters;
        restart();
    }

    public void retry() {
        failed = false;
        loadMore();
    }

    /** Next page, when there is one and nothing is loading. */
    public void loadMore() {
        if (tracked || query == null || loading || failed || !hasMore) {
            return;
        }
        loading = true;
        publish();
        int loadGeneration = generation;
        int next = page + 1;
        repository.loadPage(query, sort, filters, next, new LoadCallback<PageResult<MediaItem>>() {
            @Override
            public void onLoaded(@NonNull PageResult<MediaItem> result) {
                if (loadGeneration != generation) {
                    return;
                }
                loading = false;
                page = next;
                hasMore = result.hasMore();
                int added = add(result.items);
                publish();
                if (hasMore && added < MIN_NEW_PER_LOAD && chained < MAX_CHAINED_PAGES) {
                    chained++;
                    loadMore();
                } else {
                    chained = 0;
                }
            }

            @Override
            public void onFailed(@NonNull Exception error) {
                if (loadGeneration != generation) {
                    return;
                }
                Log.w(TAG, "Browse page failed to load", error);
                loading = false;
                failed = true;
                chained = 0;
                publish();
            }
        });
    }

    @Override
    protected void onCleared() {
        library.getEntries().removeObserver(libraryObserver);
    }

    private void restart() {
        generation++;
        items.clear();
        keys.clear();
        page = 0;
        hasMore = true;
        loading = false;
        failed = false;
        chained = 0;
        if (tracked || query == null) {
            showTracked();
        } else {
            loadMore();
        }
    }

    /** Adds the titles that pass; returns how many were added. */
    private int add(List<MediaItem> page) {
        boolean showLibrary = UserPreferences.getInstance().isShowLibraryInBrowse();
        boolean filterHere = query != null && query.getKind() != BrowseQuery.Kind.DISCOVER;
        int added = 0;
        for (MediaItem item : page) {
            if (keys.contains(item.getKey())
                    || (!showLibrary && isInLibrary(item))
                    || (filterHere && !filters.accepts(item.getScore(), item.getYear()))) {
                continue;
            }
            keys.add(item.getKey());
            items.add(item);
            added++;
        }
        return added;
    }

    /** Asks for each genre's own list, so the card shows the title that opens first in it. */
    private void loadGenrePosters() {
        String region = SelectionRepository.getInstance().getRegion();
        Map<String, String> found = new HashMap<>();
        for (MediaCollection genre : TmdbQueries.genresFor(getScope())) {
            repository.loadPage(TmdbQueries.forCollection(genre, region), SortOption.DEFAULT,
                    FilterState.any(), 1, new LoadCallback<PageResult<MediaItem>>() {
                        @Override
                        public void onLoaded(@NonNull PageResult<MediaItem> result) {
                            String poster = firstPoster(result.items);
                            if (poster != null) {
                                found.put(genre.getId(), poster);
                                genrePosters.setValue(new HashMap<>(found));
                            }
                        }

                        @Override
                        public void onFailed(@NonNull Exception error) {
                            // The card keeps its colour.
                            Log.w(TAG, "Genre poster failed to load", error);
                        }
                    });
        }
    }

    @Nullable
    private String firstPoster(List<MediaItem> titles) {
        boolean showLibrary = UserPreferences.getInstance().isShowLibraryInBrowse();
        for (MediaItem title : titles) {
            if (title.getPosterPath() != null && (showLibrary || !isInLibrary(title))) {
                return title.getPosterPath();
            }
        }
        return null;
    }

    private boolean isInLibrary(MediaItem item) {
        LibraryEntry entry = library.get(item.getKey());
        return entry != null && (entry.isSeen() || entry.isToSee() || entry.isTracked());
    }

    private void showTracked() {
        List<LibraryEntry> shows = new ArrayList<>();
        for (LibraryEntry entry : library.getAll()) {
            if (entry.isTv() && entry.isTracked()
                    && filters.accepts(entry.getScore(), entry.getYear())) {
                shows.add(entry);
            }
        }
        Collections.sort(shows, trackedOrder(sort));
        items.clear();
        for (LibraryEntry entry : shows) {
            items.add(entry.toMediaItem());
        }
        publish();
    }

    private static Comparator<LibraryEntry> trackedOrder(SortOption sort) {
        switch (sort) {
            case ALPHABETICAL:
                return (a, b) -> a.getTitle().toLowerCase(Locale.getDefault())
                        .compareTo(b.getTitle().toLowerCase(Locale.getDefault()));
            case NEWEST:
                return (a, b) -> Integer.compare(orZero(b.getYear()), orZero(a.getYear()));
            case MOST_POPULAR:
            case BEST_SCORE:
                return (a, b) -> Integer.compare(orZero(b.getScore()), orZero(a.getScore()));
            case DEFAULT:
            default:
                return (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt());
        }
    }

    private static int orZero(@Nullable Integer value) {
        return value == null ? 0 : value;
    }

    private void publish() {
        state.setValue(new State(Collections.unmodifiableList(new ArrayList<>(items)),
                loading, failed));
    }
}
