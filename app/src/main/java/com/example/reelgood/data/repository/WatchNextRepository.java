package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.EpisodeCard;
import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.TmdbMapper;
import com.example.reelgood.data.remote.dto.TmdbDetails;
import com.example.reelgood.data.remote.dto.TmdbWatchProviders;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;

/**
 * Watch Next: for every tracked show, the next episode the user hasn't seen
 * ("Continue Watching") and the next one still to air ("Coming Soon").
 */
public final class WatchNextRepository {

    /** Only the parts Watch Next needs; cached separately from the full details. */
    private static final String EXTRAS = "watch/providers";

    private static WatchNextRepository instance;

    private final TmdbApiService api;
    private final DetailsRepository details;

    /** The two Watch Next lists. */
    public static final class Episodes {
        public final List<EpisodeCard> continueWatching;
        public final List<EpisodeCard> comingSoon;

        Episodes(List<EpisodeCard> continueWatching, List<EpisodeCard> comingSoon) {
            this.continueWatching = Collections.unmodifiableList(continueWatching);
            this.comingSoon = Collections.unmodifiableList(comingSoon);
        }
    }

    private WatchNextRepository() {
        api = RetrofitClient.getApiService();
        details = DetailsRepository.getInstance();
    }

    @NonNull
    public static synchronized WatchNextRepository getInstance() {
        if (instance == null) {
            instance = new WatchNextRepository();
        }
        return instance;
    }

    /**
     * @param tracked        tracked shows, most recently tracked first
     * @param onlyOnServices leave out episodes not included with the user's services
     */
    public void load(@NonNull List<LibraryEntry> tracked, @NonNull String region,
                     @NonNull List<StreamingService> picked, boolean onlyOnServices,
                     @NonNull LoadCallback<Episodes> callback) {
        TmdbTasks.run(() -> fetch(tracked, region, picked, onlyOnServices), callback);
    }

    private Episodes fetch(List<LibraryEntry> tracked, String region,
                           List<StreamingService> picked, boolean onlyOnServices)
            throws IOException {
        List<Call<TmdbDetails>> calls = new ArrayList<>();
        for (LibraryEntry entry : tracked) {
            calls.add(api.details(TmdbApiService.TV, entry.getTmdbId(), EXTRAS));
        }
        List<TmdbDetails> shows = calls.isEmpty() ? Collections.emptyList()
                : TmdbTasks.executeEach(calls);

        List<EpisodeCard> continueWatching = new ArrayList<>();
        List<EpisodeCard> comingSoon = new ArrayList<>();
        boolean anyLoaded = tracked.isEmpty();
        for (int i = 0; i < tracked.size(); i++) {
            TmdbDetails show = shows.get(i);
            if (show == null) {
                continue;
            }
            anyLoaded = true;
            LibraryEntry entry = tracked.get(i);
            MediaItem item = entry.toMediaItem();
            TmdbWatchProviders providers = show.getWatchProviders();
            TmdbWatchProviders.Region offers = providers != null ? providers.getRegion(region) : null;
            StreamingService service = WatchOptions.best(offers, picked);
            boolean onServices = WatchOptions.isOnServices(offers, picked);

            EpisodeInfo next = nextUnwatched(show, entry);
            if (next != null && (!onlyOnServices || onServices)) {
                continueWatching.add(new EpisodeCard(item, withDetails(show.getId(), next),
                        service));
            }
            EpisodeInfo upcoming = upcoming(show.getNextEpisodeToAir());
            if (upcoming != null) {
                comingSoon.add(new EpisodeCard(item, upcoming, service));
            }
        }
        if (!anyLoaded) {
            throw new IOException("Could not load tracked shows");
        }
        Collections.sort(comingSoon, Comparator.comparing(
                (EpisodeCard card) -> card.episode.getAirLocalDate(),
                Comparator.nullsLast(Comparator.naturalOrder())));
        return new Episodes(continueWatching, comingSoon);
    }

    /**
     * The first aired episode the user hasn't marked seen, in season order (specials skipped).
     * Null when they're caught up or nothing has aired.
     */
    @Nullable
    static EpisodeInfo nextUnwatched(@NonNull TmdbDetails show, @NonNull LibraryEntry entry) {
        TmdbDetails.Episode last = show.getLastEpisodeToAir();
        if (last == null) {
            return null;
        }
        List<TmdbDetails.Season> seasons = new ArrayList<>(show.getSeasons());
        Collections.sort(seasons, Comparator.comparingInt(TmdbDetails.Season::getSeasonNumber));
        for (TmdbDetails.Season season : seasons) {
            int number = season.getSeasonNumber();
            if (number <= 0 || number > last.getSeasonNumber()) {
                continue;
            }
            int aired = number == last.getSeasonNumber() ? last.getEpisodeNumber()
                    : season.getEpisodeCount();
            for (int episode = 1; episode <= aired; episode++) {
                if (!entry.isEpisodeWatched(number, episode)) {
                    return new EpisodeInfo(number, episode, null, null, null, null);
                }
            }
        }
        return null;
    }

    /** Adds the episode's name, date and still from its season, when TMDB has them. */
    private EpisodeInfo withDetails(int tvId, EpisodeInfo episode) {
        try {
            for (EpisodeInfo info : details.fetchSeason(tvId, episode.season)) {
                if (info.number == episode.number) {
                    return info;
                }
            }
        } catch (IOException ignored) {
            // The card still shows "S1 E5" without the name.
        }
        return episode;
    }

    /** The announced next episode, unless TMDB still lists one that has already aired. */
    @Nullable
    private static EpisodeInfo upcoming(@Nullable TmdbDetails.Episode episode) {
        EpisodeInfo info = TmdbMapper.toEpisode(episode);
        if (info == null) {
            return null;
        }
        LocalDate date = info.getAirLocalDate();
        return date == null || !date.isBefore(LocalDate.now()) ? info : null;
    }
}
