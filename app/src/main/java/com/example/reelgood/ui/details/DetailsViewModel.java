package com.example.reelgood.ui.details;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.Genre;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.MediaDetails;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.repository.DetailsRepository;
import com.example.reelgood.data.repository.LibraryRepository;
import com.example.reelgood.data.repository.LoadCallback;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.ui.common.CollectionPosters;

import java.util.List;
import java.util.Map;

/**
 * Loads one title's details (and its "More X" row) and applies the user's
 * actions on it: To See / Track, Seen It and Rate It, saved in the on-device library.
 */
public class DetailsViewModel extends ViewModel {

    private static final String TAG = "DetailsViewModel";

    /** Where loading stands; {@code details} is set once loaded. */
    public static final class State {
        @Nullable
        public final MediaDetails details;
        public final boolean failed;

        State(@Nullable MediaDetails details, boolean failed) {
            this.details = details;
            this.failed = failed;
        }
    }

    private final DetailsRepository repository = DetailsRepository.getInstance();
    private final LibraryRepository library = LibraryRepository.getInstance();
    private final MutableLiveData<State> state = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> moreOfGenre = new MutableLiveData<>();
    private final CollectionPosters relatedPosters = new CollectionPosters();
    @Nullable
    private LiveData<LibraryEntry> entry;
    @Nullable
    private MediaItem item;
    private boolean loading;
    private boolean cleared;

    /** Starts loading {@code start}; later calls (e.g. after rotation) change nothing. */
    public void init(@NonNull MediaItem start) {
        if (item != null) {
            return;
        }
        item = start;
        String key = start.getKey();
        entry = Transformations.map(library.getEntries(), entries -> entries.get(key));
        load();
    }

    public void retry() {
        load();
    }

    private void load() {
        if (item == null || loading) {
            return;
        }
        loading = true;
        state.setValue(new State(null, false));
        SelectionRepository selection = SelectionRepository.getInstance();
        repository.loadDetails(item.isTvShow(), item.getTmdbId(), selection.getRegion(),
                selection.getServices(), new LoadCallback<MediaDetails>() {
                    @Override
                    public void onLoaded(@NonNull MediaDetails result) {
                        loading = false;
                        if (cleared) {
                            return;
                        }
                        state.setValue(new State(result, false));
                        // Keep saved library entries up to date with fresh poster / score.
                        library.updateExisting(result.item.getKey(),
                                saved -> saved.updateFrom(result.item));
                        loadMoreOfGenre(result, selection.getRegion());
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        loading = false;
                        Log.w(TAG, "Details failed to load", error);
                        if (!cleared) {
                            state.setValue(new State(null, true));
                        }
                    }
                });
    }

    private void loadMoreOfGenre(MediaDetails details, String region) {
        if (details.genres.isEmpty()) {
            return;
        }
        Genre genre = details.genres.get(0);
        repository.loadMoreOfGenre(details.item.isTvShow(), genre.id, details.item.getTmdbId(),
                region, new LoadCallback<List<MediaItem>>() {
                    @Override
                    public void onLoaded(@NonNull List<MediaItem> result) {
                        if (!cleared) {
                            moreOfGenre.setValue(result);
                        }
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        Log.w(TAG, "More-of-genre row failed to load", error);
                    }
                });
    }

    @NonNull
    public LiveData<State> getState() {
        return state;
    }

    @NonNull
    public LiveData<List<MediaItem>> getMoreOfGenre() {
        return moreOfGenre;
    }

    /** Posters for the Related Collections cards, by collection id. */
    @NonNull
    public LiveData<Map<String, String>> getRelatedPosters() {
        return relatedPosters.get();
    }

    public void loadRelatedPosters(@NonNull List<MediaCollection> collections) {
        relatedPosters.load(collections);
    }

    /** The title's library entry; null value while it isn't in the library. */
    @NonNull
    public LiveData<LibraryEntry> getEntry() {
        return entry != null ? entry : new MutableLiveData<>();
    }

    /** The best known version of the title (full details once loaded). */
    @Nullable
    public MediaItem getItem() {
        State current = state.getValue();
        return current != null && current.details != null ? current.details.item : item;
    }

    /** To See for movies, Track for shows. Returns true when it was just turned on. */
    public boolean toggleListed() {
        MediaItem current = getItem();
        if (current == null) {
            return false;
        }
        LibraryEntry saved = library.get(current.getKey());
        if (current.isTvShow()) {
            boolean on = saved == null || !saved.isTracked();
            library.setTracked(current, on);
            return on;
        }
        boolean on = saved == null || !saved.isToSee();
        library.setToSee(current, on);
        return on;
    }

    public void toggleSeen() {
        MediaItem current = getItem();
        if (current != null) {
            LibraryEntry saved = library.get(current.getKey());
            library.setSeen(current, saved == null || !saved.isSeen());
        }
    }

    /** 1-5 stars, or 0 to clear. Rating a title also marks it seen. */
    public void rate(int stars) {
        MediaItem current = getItem();
        if (current == null) {
            return;
        }
        library.setRating(current, stars);
        if (stars > 0) {
            library.setSeen(current, true);
        }
    }

    public int getRating() {
        MediaItem current = getItem();
        LibraryEntry saved = current == null ? null : library.get(current.getKey());
        return saved == null ? 0 : saved.getRating();
    }

    @Override
    protected void onCleared() {
        cleared = true;
    }
}
