package com.example.reelgood.ui.common;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelgood.data.local.UserPreferences;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Posters for collection cards: each card gets the first title of the list it opens. */
public final class CollectionPosters {

    private static final String TAG = "CollectionPosters";

    private final Map<String, String> found = new HashMap<>();
    private final MutableLiveData<Map<String, String>> posters = new MutableLiveData<>();
    private boolean requested;

    /** Poster paths by collection id, growing as they arrive. */
    @NonNull
    public LiveData<Map<String, String>> get() {
        return posters;
    }

    /** Loads once; later calls (e.g. after rotation) change nothing. */
    public void load(@NonNull List<MediaCollection> collections) {
        if (requested) {
            return;
        }
        requested = true;
        String region = SelectionRepository.getInstance().getRegion();
        for (MediaCollection collection : collections) {
            BrowseRepository.getInstance().loadPage(
                    TmdbQueries.forCollection(collection, region), SortOption.DEFAULT,
                    FilterState.any(), 1, new LoadCallback<PageResult<MediaItem>>() {
                        @Override
                        public void onLoaded(@NonNull PageResult<MediaItem> result) {
                            String poster = firstPoster(result.items);
                            if (poster != null) {
                                found.put(collection.getId(), poster);
                                posters.setValue(new HashMap<>(found));
                            }
                        }

                        @Override
                        public void onFailed(@NonNull Exception error) {
                            // The card keeps its colour.
                            Log.w(TAG, "Collection poster failed to load", error);
                        }
                    });
        }
    }

    /** Skips titles the opened list would hide because they are in the user's library. */
    @Nullable
    private static String firstPoster(List<MediaItem> titles) {
        boolean showLibrary = UserPreferences.getInstance().isShowLibraryInBrowse();
        for (MediaItem title : titles) {
            if (title.getPosterPath() != null && (showLibrary || !isInLibrary(title))) {
                return title.getPosterPath();
            }
        }
        return null;
    }

    private static boolean isInLibrary(MediaItem item) {
        LibraryEntry entry = LibraryRepository.getInstance().get(item.getKey());
        return entry != null && (entry.isSeen() || entry.isToSee() || entry.isTracked());
    }
}
