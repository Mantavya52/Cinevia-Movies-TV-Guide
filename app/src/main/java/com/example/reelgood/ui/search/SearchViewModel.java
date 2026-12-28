package com.example.reelgood.ui.search;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.CreditPerson;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.PageResult;
import com.example.reelgood.data.repository.LoadCallback;
import com.example.reelgood.data.repository.SearchRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Search as you type (after a short pause): titles and people are searched separately,
 * each only when its tab is open, and each loads more pages as it scrolls.
 */
public class SearchViewModel extends ViewModel {

    private static final String TAG = "SearchViewModel";
    private static final long DEBOUNCE_MS = 350L;

    public static final int TAB_TITLES = 0;
    public static final int TAB_PEOPLE = 1;

    /** Results of one tab for the current query. */
    public static final class Results<T> {
        public final String query;
        public final List<T> items;
        public final boolean loading;
        public final boolean failed;

        Results(@NonNull String query, @NonNull List<T> items, boolean loading, boolean failed) {
            this.query = query;
            this.items = items;
            this.loading = loading;
            this.failed = failed;
        }
    }

    private final SearchRepository repository = SearchRepository.getInstance();
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** True while a search waits for the typing pause. */
    private boolean searchPending;
    private final Runnable search = () -> {
        searchPending = false;
        runSearch();
    };

    private final MutableLiveData<Results<MediaItem>> titles = new MutableLiveData<>();
    private final MutableLiveData<Results<CreditPerson>> people = new MutableLiveData<>();
    private final Paging<MediaItem> titlePaging = new Paging<>();
    private final Paging<CreditPerson> peoplePaging = new Paging<>();

    private String query = "";
    private int tab = TAB_TITLES;
    private boolean cleared;

    @NonNull
    public LiveData<Results<MediaItem>> getTitles() {
        return titles;
    }

    @NonNull
    public LiveData<Results<CreditPerson>> getPeople() {
        return people;
    }

    @NonNull
    public String getQuery() {
        return query;
    }

    public int getTab() {
        return tab;
    }

    public void setQuery(@NonNull String text) {
        String trimmed = text.trim();
        if (trimmed.equals(query)) {
            return;
        }
        query = trimmed;
        handler.removeCallbacks(search);
        searchPending = false;
        titlePaging.reset(query);
        peoplePaging.reset(query);
        publishTitles();
        publishPeople();
        searchPending = !query.isEmpty();
        if (searchPending) {
            handler.postDelayed(search, DEBOUNCE_MS);
        }
    }

    public void setTab(int newTab) {
        tab = newTab;
        if (!query.isEmpty() && !searchPending) {
            runSearch();
        }
    }

    /** Searches the open tab, unless it already has results for this query. */
    private void runSearch() {
        if (tab == TAB_TITLES && titlePaging.page == 0) {
            loadMoreTitles();
        } else if (tab == TAB_PEOPLE && peoplePaging.page == 0) {
            loadMorePeople();
        }
    }

    public void loadMoreTitles() {
        if (!titlePaging.canLoad()) {
            return;
        }
        String forQuery = query;
        titlePaging.loading = true;
        publishTitles();
        repository.searchTitles(forQuery, titlePaging.page + 1,
                titlePaging.callback(forQuery, this::publishTitles));
    }

    public void loadMorePeople() {
        if (!peoplePaging.canLoad()) {
            return;
        }
        String forQuery = query;
        peoplePaging.loading = true;
        publishPeople();
        repository.searchPeople(forQuery, peoplePaging.page + 1,
                peoplePaging.callback(forQuery, this::publishPeople));
    }

    public void retry() {
        titlePaging.failed = false;
        peoplePaging.failed = false;
        if (tab == TAB_TITLES) {
            loadMoreTitles();
        } else {
            loadMorePeople();
        }
    }

    private void publishTitles() {
        titles.setValue(titlePaging.snapshot());
    }

    private void publishPeople() {
        people.setValue(peoplePaging.snapshot());
    }

    @Override
    protected void onCleared() {
        cleared = true;
        handler.removeCallbacks(search);
    }

    /** Page bookkeeping for one tab. */
    private final class Paging<T> {
        String query = "";
        final List<T> items = new ArrayList<>();
        int page;
        boolean hasMore = true;
        boolean loading;
        boolean failed;

        void reset(String newQuery) {
            query = newQuery;
            items.clear();
            page = 0;
            hasMore = true;
            loading = false;
            failed = false;
        }

        boolean canLoad() {
            return !query.isEmpty() && !loading && !failed && hasMore;
        }

        Results<T> snapshot() {
            // Before the first page arrives (also during the typing pause) nothing is known yet,
            // so it counts as loading instead of "No results".
            boolean waiting = page == 0 && !failed && !query.isEmpty();
            return new Results<>(query, Collections.unmodifiableList(new ArrayList<>(items)),
                    loading || waiting, failed);
        }

        LoadCallback<PageResult<T>> callback(String forQuery, Runnable publish) {
            return new LoadCallback<PageResult<T>>() {
                @Override
                public void onLoaded(@NonNull PageResult<T> result) {
                    if (cleared || !forQuery.equals(query)) {
                        return;
                    }
                    loading = false;
                    page = result.page;
                    hasMore = result.hasMore();
                    items.addAll(result.items);
                    publish.run();
                }

                @Override
                public void onFailed(@NonNull Exception error) {
                    if (cleared || !forQuery.equals(query)) {
                        return;
                    }
                    Log.w(TAG, "Search failed", error);
                    loading = false;
                    failed = true;
                    publish.run();
                }
            };
        }
    }
}
