package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.CreditPerson;
import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.Genre;
import com.example.reelgood.data.model.MediaDetails;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.SeasonSummary;
import com.example.reelgood.data.model.SortOption;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.TmdbMapper;
import com.example.reelgood.data.remote.dto.TmdbDetails;
import com.example.reelgood.data.remote.dto.TmdbSeason;
import com.example.reelgood.data.remote.dto.TmdbWatchProviders;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A title's details, its seasons' episodes, and "more like this" rows. */
public final class DetailsRepository {

    private static final int MAX_CAST = 20;
    private static final int ROW_SIZE = 20;
    private static final String YOUTUBE = "YouTube";

    private static DetailsRepository instance;

    private final TmdbApiService api;
    private final BrowseRepository browse;

    private DetailsRepository() {
        api = RetrofitClient.getApiService();
        browse = BrowseRepository.getInstance();
    }

    @NonNull
    public static synchronized DetailsRepository getInstance() {
        if (instance == null) {
            instance = new DetailsRepository();
        }
        return instance;
    }

    public void loadDetails(boolean tv, int tmdbId, @NonNull String region,
                            @NonNull List<StreamingService> picked,
                            @NonNull LoadCallback<MediaDetails> callback) {
        TmdbTasks.run(() -> fetchDetails(tv, tmdbId, region, picked), callback);
    }

    /** Other popular titles of the same genre, without the title itself. */
    public void loadMoreOfGenre(boolean tv, int genreId, int excludeId, @NonNull String region,
                                @NonNull LoadCallback<List<MediaItem>> callback) {
        TmdbTasks.run(() -> {
            List<MediaItem> items = browse.fetchPage(TmdbQueries.moreOfGenre(tv, genreId, region),
                    SortOption.DEFAULT, FilterState.any(), 1).items;
            List<MediaItem> list = new ArrayList<>();
            for (MediaItem item : items) {
                if (item.getTmdbId() != excludeId && list.size() < ROW_SIZE) {
                    list.add(item);
                }
            }
            return list;
        }, callback);
    }

    public void loadSeason(int tvId, int seasonNumber,
                           @NonNull LoadCallback<List<EpisodeInfo>> callback) {
        TmdbTasks.run(() -> fetchSeason(tvId, seasonNumber), callback);
    }

    @NonNull
    List<EpisodeInfo> fetchSeason(int tvId, int seasonNumber) throws IOException {
        TmdbSeason season = TmdbTasks.execute(api.season(tvId, seasonNumber));
        List<EpisodeInfo> episodes = new ArrayList<>();
        for (TmdbDetails.Episode episode : season.getEpisodes()) {
            EpisodeInfo info = TmdbMapper.toEpisode(episode);
            if (info != null) {
                episodes.add(info);
            }
        }
        return episodes;
    }

    @NonNull
    MediaDetails fetchDetails(boolean tv, int tmdbId, @NonNull String region,
                              @NonNull List<StreamingService> picked) throws IOException {
        TmdbDetails details = TmdbTasks.execute(api.details(
                tv ? TmdbApiService.TV : TmdbApiService.MOVIE, tmdbId,
                tv ? TmdbApiService.TV_EXTRAS : TmdbApiService.MOVIE_EXTRAS));

        String title = tv ? TmdbMapper.firstNonEmpty(details.getName(), details.getTitle())
                : TmdbMapper.firstNonEmpty(details.getTitle(), details.getName());
        Integer year = TmdbMapper.year(tv ? details.getFirstAirDate() : details.getReleaseDate());
        MediaItem item = new MediaItem(details.getId(), tv, title != null ? title : "",
                details.getPosterPath(),
                TmdbMapper.score(details.getVoteAverage(), details.getVoteCount()), year);

        List<Genre> genres = new ArrayList<>();
        for (TmdbDetails.Genre genre : details.getGenres()) {
            if (genre.getName() != null) {
                genres.add(new Genre(genre.getId(), genre.getName()));
            }
        }

        TmdbWatchProviders providers = details.getWatchProviders();
        TmdbWatchProviders.Region offers = providers != null ? providers.getRegion(region) : null;

        List<SeasonSummary> seasons = new ArrayList<>();
        for (TmdbDetails.Season season : details.getSeasons()) {
            if (season.getSeasonNumber() > 0 && season.getEpisodeCount() > 0) {
                seasons.add(new SeasonSummary(season.getSeasonNumber(), season.getName(),
                        season.getEpisodeCount(), TmdbMapper.year(season.getAirDate())));
            }
        }

        return new MediaDetails(item, emptyToNull(details.getOverview()),
                details.getBackdropPath(), details.getCertification(region),
                Collections.unmodifiableList(genres), runtime(details, tv),
                tv ? details.getNumberOfSeasons() : null, details.getVoteCount(),
                details.getPopularity(),
                Collections.unmodifiableList(WatchOptions.build(offers, picked, true)),
                offers != null ? offers.getLink() : null, trailerKey(details),
                Collections.unmodifiableList(credits(details)),
                Collections.unmodifiableList(
                        TmdbMapper.toItems(details.getRecommendations(), tv, ROW_SIZE)),
                Collections.unmodifiableList(seasons),
                TmdbMapper.toEpisode(details.getLastEpisodeToAir()),
                TmdbMapper.toEpisode(details.getNextEpisodeToAir()));
    }

    @Nullable
    private static Integer runtime(TmdbDetails details, boolean tv) {
        if (!tv) {
            Integer runtime = details.getRuntime();
            return runtime != null && runtime > 0 ? runtime : null;
        }
        for (Integer minutes : details.getEpisodeRunTime()) {
            if (minutes != null && minutes > 0) {
                return minutes;
            }
        }
        TmdbDetails.Episode last = details.getLastEpisodeToAir();
        return last != null && last.getRuntime() != null && last.getRuntime() > 0
                ? last.getRuntime() : null;
    }

    /** An official YouTube trailer, else any YouTube trailer, else a teaser. */
    @Nullable
    private static String trailerKey(TmdbDetails details) {
        String anyTrailer = null;
        String teaser = null;
        for (TmdbDetails.Video video : details.getVideos()) {
            if (!YOUTUBE.equals(video.getSite()) || video.getKey() == null) {
                continue;
            }
            if ("Trailer".equals(video.getType())) {
                if (video.isOfficial()) {
                    return video.getKey();
                }
                if (anyTrailer == null) {
                    anyTrailer = video.getKey();
                }
            } else if ("Teaser".equals(video.getType()) && teaser == null) {
                teaser = video.getKey();
            }
        }
        return anyTrailer != null ? anyTrailer : teaser;
    }

    /** Creators, directors and writers first (jobs joined, each person once), then the cast. */
    private static List<CreditPerson> credits(TmdbDetails details) {
        Map<Integer, List<String>> jobs = new LinkedHashMap<>();
        Map<Integer, TmdbDetails.CrewMember> crew = new LinkedHashMap<>();
        for (TmdbDetails.CrewMember member : details.getCreators()) {
            if (member.getName() != null) {
                addJob(jobs, crew, member, "Creator");
            }
        }
        for (TmdbDetails.CrewMember member : details.getCrew()) {
            String job = member.getJob();
            if (member.getName() == null
                    || !("Director".equals(job) || "Screenplay".equals(job)
                    || "Writer".equals(job) || "Creator".equals(job))) {
                continue;
            }
            addJob(jobs, crew, member, job);
        }
        List<CreditPerson> people = new ArrayList<>();
        for (TmdbDetails.CrewMember member : crew.values()) {
            people.add(new CreditPerson(member.getId(), member.getName(), member.getProfilePath(),
                    android.text.TextUtils.join(", ", jobs.get(member.getId()))));
        }
        int cast = 0;
        for (TmdbDetails.CastMember member : details.getCast()) {
            if (member.getName() == null || cast >= MAX_CAST) {
                continue;
            }
            people.add(new CreditPerson(member.getId(), member.getName(), member.getProfilePath(),
                    emptyToNull(member.getCharacter())));
            cast++;
        }
        return people;
    }

    private static void addJob(Map<Integer, List<String>> jobs,
                               Map<Integer, TmdbDetails.CrewMember> crew,
                               TmdbDetails.CrewMember member, String job) {
        List<String> list = jobs.get(member.getId());
        if (list == null) {
            list = new ArrayList<>();
            jobs.put(member.getId(), list);
            crew.put(member.getId(), member);
        }
        if (!list.contains(job)) {
            list.add(job);
        }
    }

    @Nullable
    private static String emptyToNull(@Nullable String text) {
        return text == null || text.trim().isEmpty() ? null : text.trim();
    }
}
