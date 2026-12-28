package com.example.reelgood.ui.watchnext;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.data.model.EpisodeCard;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.repository.LibraryRepository;
import com.example.reelgood.data.repository.LoadCallback;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.data.repository.WatchNextRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Watch Next: next episodes of tracked shows (Continue Watching / Coming Soon) and the user's
 * To See and seen movies. Episodes reload when tracked shows or marked episodes change,
 * or when the country, services or "only on services" setting change.
 */
public class WatchNextViewModel extends ViewModel {

    private static final String TAG = "WatchNextViewModel";

    /** Episode lists and their load state. */
    public static final class EpisodesState {
        public final List<EpisodeCard> continueWatching;
        public final List<EpisodeCard> comingSoon;
        public final boolean loading;
        public final boolean failed;

        EpisodesState(@NonNull List<EpisodeCard> continueWatching,
                      @NonNull List<EpisodeCard> comingSoon, boolean loading, boolean failed) {
            this.continueWatching = continueWatching;
            this.comingSoon = comingSoon;
            this.loading = loading;
            this.failed = failed;
        }
    }

    private final LibraryRepository library = LibraryRepository.getInstance();
    private final MutableLiveData<EpisodesState> episodes = new MutableLiveData<>(
            new EpisodesState(Collections.emptyList(), Collections.emptyList(), false, false));
    private final MutableLiveData<List<MediaItem>> toSee = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> seen = new MutableLiveData<>();
    private final Observer<Map<String, LibraryEntry>> libraryObserver = entries -> onLibrary();

    /** What the episode lists were last loaded for; reload when it changes. */
    @Nullable
    private String loadedSignature;
    private int generation;
    private boolean cleared;

    public WatchNextViewModel() {
        library.getEntries().observeForever(libraryObserver);
    }

    @NonNull
    public LiveData<EpisodesState> getEpisodes() {
        return episodes;
    }

    @NonNull
    public LiveData<List<MediaItem>> getToSee() {
        return toSee;
    }

    @NonNull
    public LiveData<List<MediaItem>> getSeen() {
        return seen;
    }

    /** Call when the tab shows again: picks up changes made in Settings. */
    public void refresh() {
        onLibrary();
    }

    public void retry() {
        loadedSignature = null;
        onLibrary();
    }

    public void markSeen(@NonNull EpisodeCard card) {
        library.setEpisodeWatched(card.show, card.episode.season, card.episode.number, true);
    }

    private void onLibrary() {
        List<LibraryEntry> all = library.getAll();
        List<LibraryEntry> tracked = new ArrayList<>();
        List<LibraryEntry> toSeeMovies = new ArrayList<>();
        List<LibraryEntry> seenMovies = new ArrayList<>();
        for (LibraryEntry entry : all) {
            if (entry.isTv()) {
                if (entry.isTracked()) {
                    tracked.add(entry);
                }
            } else if (entry.isToSee() && !entry.isSeen()) {
                toSeeMovies.add(entry);
            } else if (entry.isSeen()) {
                seenMovies.add(entry);
            }
        }
        // Most recently added first.
        Collections.sort(tracked, (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt()));
        Collections.sort(toSeeMovies, (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt()));
        Collections.sort(seenMovies, (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt()));
        toSee.setValue(items(toSeeMovies));
        seen.setValue(items(seenMovies));
        loadEpisodes(tracked);
    }

    private static List<MediaItem> items(List<LibraryEntry> entries) {
        List<MediaItem> list = new ArrayList<>();
        for (LibraryEntry entry : entries) {
            list.add(entry.toMediaItem());
        }
        return Collections.unmodifiableList(list);
    }

    private void loadEpisodes(List<LibraryEntry> tracked) {
        SelectionRepository selection = SelectionRepository.getInstance();
        boolean onlyOnServices = UserPreferences.getInstance().isOnlyEpisodesOnServices();
        String signature = signature(tracked, selection, onlyOnServices);
        if (signature.equals(loadedSignature)) {
            return;
        }
        loadedSignature = signature;
        int loadGeneration = ++generation;
        if (tracked.isEmpty()) {
            episodes.setValue(new EpisodesState(Collections.emptyList(),
                    Collections.emptyList(), false, false));
            return;
        }
        EpisodesState current = episodes.getValue();
        episodes.setValue(new EpisodesState(
                current != null ? current.continueWatching : Collections.emptyList(),
                current != null ? current.comingSoon : Collections.emptyList(), true, false));
        WatchNextRepository.getInstance().load(tracked, selection.getRegion(),
                selection.getServices(), onlyOnServices,
                new LoadCallback<WatchNextRepository.Episodes>() {
                    @Override
                    public void onLoaded(@NonNull WatchNextRepository.Episodes result) {
                        if (!cleared && loadGeneration == generation) {
                            episodes.setValue(new EpisodesState(result.continueWatching,
                                    result.comingSoon, false, false));
                        }
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        Log.w(TAG, "Watch Next episodes failed to load", error);
                        if (!cleared && loadGeneration == generation) {
                            loadedSignature = null;
                            EpisodesState last = episodes.getValue();
                            episodes.setValue(new EpisodesState(
                                    last != null ? last.continueWatching : Collections.emptyList(),
                                    last != null ? last.comingSoon : Collections.emptyList(),
                                    false, true));
                        }
                    }
                });
    }

    /** Tracked shows with their marked episodes, plus the settings that change the lists. */
    private static String signature(List<LibraryEntry> tracked, SelectionRepository selection,
                                    boolean onlyOnServices) {
        StringBuilder builder = new StringBuilder();
        builder.append(selection.getRegion()).append('|')
                .append(new TreeSet<>(selection.getServiceIds())).append('|')
                .append(onlyOnServices);
        for (LibraryEntry entry : tracked) {
            builder.append('|').append(entry.getKey()).append(':')
                    .append(new TreeSet<>(entry.getWatchedEpisodes()));
        }
        return builder.toString();
    }

    @Override
    protected void onCleared() {
        cleared = true;
        library.getEntries().removeObserver(libraryObserver);
    }
}
