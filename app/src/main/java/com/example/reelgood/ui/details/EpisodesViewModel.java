package com.example.reelgood.ui.details;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.repository.DetailsRepository;
import com.example.reelgood.data.repository.LibraryRepository;
import com.example.reelgood.data.repository.LoadCallback;

import java.util.ArrayList;
import java.util.List;

/** One season's episodes, and marking them seen in the on-device library. */
public class EpisodesViewModel extends ViewModel {

    private static final String TAG = "EpisodesViewModel";

    private final LibraryRepository library = LibraryRepository.getInstance();
    /** Null while loading; empty list with {@link #failed} set when it failed. */
    private final MutableLiveData<List<EpisodeInfo>> episodes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> failed = new MutableLiveData<>(false);
    @Nullable
    private LiveData<LibraryEntry> entry;
    @Nullable
    private MediaItem show;
    private int season;
    private boolean cleared;

    public void init(@NonNull MediaItem showItem, int seasonNumber) {
        if (show != null) {
            return;
        }
        show = showItem;
        season = seasonNumber;
        String key = showItem.getKey();
        entry = Transformations.map(library.getEntries(), entries -> entries.get(key));
        load();
    }

    public void load() {
        if (show == null) {
            return;
        }
        failed.setValue(false);
        episodes.setValue(null);
        DetailsRepository.getInstance().loadSeason(show.getTmdbId(), season,
                new LoadCallback<List<EpisodeInfo>>() {
                    @Override
                    public void onLoaded(@NonNull List<EpisodeInfo> result) {
                        if (!cleared) {
                            episodes.setValue(result);
                        }
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        Log.w(TAG, "Season failed to load", error);
                        if (!cleared) {
                            failed.setValue(true);
                        }
                    }
                });
    }

    @NonNull
    public LiveData<List<EpisodeInfo>> getEpisodes() {
        return episodes;
    }

    @NonNull
    public LiveData<Boolean> getFailed() {
        return failed;
    }

    @NonNull
    public LiveData<LibraryEntry> getEntry() {
        return entry != null ? entry : new MutableLiveData<>();
    }

    public void setWatched(@NonNull EpisodeInfo episode, boolean watched) {
        if (show != null) {
            library.setEpisodeWatched(show, episode.season, episode.number, watched);
        }
    }

    /** True when every loaded episode is marked seen. */
    public boolean isSeasonWatched(@Nullable LibraryEntry saved) {
        List<EpisodeInfo> list = episodes.getValue();
        if (saved == null || list == null || list.isEmpty()) {
            return false;
        }
        for (EpisodeInfo episode : list) {
            if (!saved.isEpisodeWatched(episode.season, episode.number)) {
                return false;
            }
        }
        return true;
    }

    /** Marks every episode that has aired (all of them when unmarking). */
    public void setSeasonWatched(boolean watched) {
        List<EpisodeInfo> list = episodes.getValue();
        if (show == null || list == null) {
            return;
        }
        List<Integer> numbers = new ArrayList<>();
        for (EpisodeInfo episode : list) {
            if (!watched || episode.hasAired()) {
                numbers.add(episode.number);
            }
        }
        library.setEpisodesWatched(show, season, numbers, watched);
    }

    @Override
    protected void onCleared() {
        cleared = true;
    }
}
