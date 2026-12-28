package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;

import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.PageResult;
import com.example.reelgood.data.model.SortOption;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.TmdbMapper;
import com.example.reelgood.data.remote.dto.TmdbMedia;
import com.example.reelgood.data.remote.dto.TmdbPage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;

/** Pages of a browse list, with the Sort By and Filters choices applied by TMDB. */
public final class BrowseRepository {

    /** TMDB never serves more than 500 pages. */
    private static final int MAX_PAGES = 500;
    private static final int PAGE_SIZE = 20;
    private static final String TRENDING_WINDOW = "week";

    private static BrowseRepository instance;

    private final TmdbApiService api;

    private BrowseRepository() {
        api = RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized BrowseRepository getInstance() {
        if (instance == null) {
            instance = new BrowseRepository();
        }
        return instance;
    }

    public void loadPage(@NonNull BrowseQuery query, @NonNull SortOption sort,
                         @NonNull FilterState filters, int page,
                         @NonNull LoadCallback<PageResult<MediaItem>> callback) {
        TmdbTasks.run(() -> fetchPage(query, sort, filters, page), callback);
    }

    /** Loads one page right here (call from a background thread). */
    @NonNull
    PageResult<MediaItem> fetchPage(@NonNull BrowseQuery query, @NonNull SortOption sort,
                                    @NonNull FilterState filters, int page) throws IOException {
        switch (query.getKind()) {
            case TRENDING:
                return trending(query.getScope(), page);
            case FIXED:
                return new PageResult<>(moviesById(query.getFixedMovieIds()), 1, 1);
            case DISCOVER:
            default:
                return discover(query, sort, filters, page);
        }
    }

    private PageResult<MediaItem> discover(BrowseQuery query, SortOption sort,
                                           FilterState filters, int page) throws IOException {
        BrowseQuery.Scope scope = query.getScope();
        if (scope == BrowseQuery.Scope.MOVIES) {
            return discoverOne(TmdbApiService.MOVIE,
                    params(query.getMovieFilters(), false, sort, filters, page));
        }
        if (scope == BrowseQuery.Scope.TV) {
            return discoverOne(TmdbApiService.TV,
                    params(query.getTvFilters(), true, sort, filters, page));
        }
        PageResult<MediaItem> movies = discoverOne(TmdbApiService.MOVIE,
                params(query.getMovieFilters(), false, sort, filters, page));
        PageResult<MediaItem> shows = discoverOne(TmdbApiService.TV,
                params(query.getTvFilters(), true, sort, filters, page));
        List<MediaItem> mixed = TmdbMapper.interleave(movies.items, shows.items,
                movies.items.size() + shows.items.size());
        return new PageResult<>(mixed, page, Math.max(movies.totalPages, shows.totalPages));
    }

    private PageResult<MediaItem> discoverOne(String type, Map<String, String> params)
            throws IOException {
        int page = Integer.parseInt(params.get("page"));
        TmdbPage<TmdbMedia> result = TmdbTasks.execute(api.discover(type, params));
        // A page past the end of one type's list comes back empty, which is fine.
        List<MediaItem> items = TmdbMapper.toItems(result.getResults(),
                TmdbApiService.TV.equals(type), PAGE_SIZE);
        return new PageResult<>(items, page, Math.min(result.getTotalPages(), MAX_PAGES));
    }

    private PageResult<MediaItem> trending(BrowseQuery.Scope scope, int page) throws IOException {
        boolean tv = scope == BrowseQuery.Scope.TV;
        TmdbPage<TmdbMedia> result = TmdbTasks.execute(
                api.trending(tv ? TmdbApiService.TV : TmdbApiService.MOVIE, TRENDING_WINDOW, page));
        return new PageResult<>(TmdbMapper.toItems(result.getResults(), tv, PAGE_SIZE), page,
                Math.min(result.getTotalPages(), MAX_PAGES));
    }

    private List<MediaItem> moviesById(int[] ids) throws IOException {
        List<Call<TmdbMedia>> calls = new ArrayList<>(ids.length);
        for (int id : ids) {
            calls.add(api.movie(id));
        }
        return TmdbMapper.toItems(TmdbTasks.executeAll(calls), false, ids.length);
    }

    /** The query's own filters, with the sort, filter ranges and page laid on top. */
    static Map<String, String> params(@NonNull Map<String, String> base, boolean tv,
                                      @NonNull SortOption sort, @NonNull FilterState filters,
                                      int page) {
        Map<String, String> params = new HashMap<>(base);
        String dateKey = tv ? "first_air_date" : "primary_release_date";
        String today = LocalDate.now().toString();
        switch (sort) {
            case MOST_POPULAR:
                params.put("sort_by", "vote_count.desc");
                break;
            case NEWEST:
                params.put("sort_by", dateKey + ".desc");
                tighten(params, dateKey + ".lte", today, false);
                atLeast(params, "vote_count.gte", 10);
                break;
            case ALPHABETICAL:
                params.put("sort_by", tv ? "name.asc" : "title.asc");
                atLeast(params, "vote_count.gte", 50);
                break;
            case BEST_SCORE:
                params.put("sort_by", "vote_average.desc");
                atLeast(params, "vote_count.gte", tv ? 100 : 300);
                break;
            case DEFAULT:
            default:
                if (!params.containsKey("sort_by")) {
                    params.put("sort_by", TmdbQueries.BY_POPULARITY);
                }
                break;
        }
        if (filters.filtersScore()) {
            params.put("vote_average.gte", String.valueOf(filters.getMinScore() / 10.0));
            params.put("vote_average.lte", String.valueOf(filters.getMaxScore() / 10.0));
        }
        if (filters.filtersYear()) {
            tighten(params, dateKey + ".gte", filters.getMinYear() + "-01-01", true);
            tighten(params, dateKey + ".lte", filters.getMaxYear() + "-12-31", false);
        }
        params.put("page", String.valueOf(page));
        return Collections.unmodifiableMap(params);
    }

    /** Keeps the narrower of an existing date bound and a new one (ISO dates sort as text). */
    private static void tighten(Map<String, String> params, String key, String value,
                                boolean lowerBound) {
        String current = params.get(key);
        if (current == null
                || (lowerBound ? value.compareTo(current) > 0 : value.compareTo(current) < 0)) {
            params.put(key, value);
        }
    }

    private static void atLeast(Map<String, String> params, String key, int minimum) {
        String current = params.get(key);
        int value = current != null ? Integer.parseInt(current) : 0;
        params.put(key, String.valueOf(Math.max(value, minimum)));
    }
}
