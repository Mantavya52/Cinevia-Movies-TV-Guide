package com.example.reelgood.data.repository;

import android.graphics.Color;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.DiscoverRail;
import com.example.reelgood.data.model.Genre;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.TmdbProviders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Every list the app browses, written as TMDB queries in one place: the Discover rows (and
 * their "View All"), All Movies / All TV / Recently Added, genres, Featured Collections and
 * "Best of" a service.
 */
public final class TmdbQueries {

    /**
     * 2025 Oscar nominees (97th Academy Awards): the Best Picture nominees first, then
     * nominees in other major categories. TMDB movie ids, checked with TMDB search on 2026-12-26.
     */
    static final int[] OSCAR_NOMINEES_2025 = {
            549509,  // The Brutalist
            1182047, // The Apprentice
            1064213, // Anora
            661539,  // A Complete Unknown
            974576,  // Conclave
            693134,  // Dune: Part Two
            974950,  // Emilia Pérez
            1000837, // I'm Still Here
            1028196, // Nickel Boys
            933260,  // The Substance
            402431,  // Wicked
            1155828, // Sing Sing
            1013850, // A Real Pain
            1211472, // September 5
            823219,  // Flow
            1184918, // The Wild Robot
            1022789, // Inside Out 2
            426063,  // Nosferatu
            558449,  // Gladiator II
            1278263, // The Seed of the Sacred Fig
    };

    /** Movies directed by women. TMDB ids, checked with TMDB search on 2026-12-26. */
    private static final int[] FEMALE_DIRECTORS = {
            346698,  // Barbie (Greta Gerwig)
            391713,  // Lady Bird (Greta Gerwig)
            331482,  // Little Women (Greta Gerwig)
            581734,  // Nomadland (Chloé Zhao)
            12162,   // The Hurt Locker (Kathryn Bigelow)
            97630,   // Zero Dark Thirty (Kathryn Bigelow)
            153,     // Lost in Translation (Sofia Coppola)
            600583,  // The Power of the Dog (Jane Campion)
            713,     // The Piano (Jane Campion)
            915935,  // Anatomy of a Fall (Justine Triet)
            666277,  // Past Lives (Celine Song)
            965150,  // Aftersun (Charlotte Wells)
            531428,  // Portrait of a Lady on Fire (Céline Sciamma)
            582014,  // Promising Young Woman (Emerald Fennell)
            297762,  // Wonder Woman (Patty Jenkins)
            273895,  // Selma (Ava DuVernay)
            776503,  // CODA (Sian Heder)
            565310,  // The Farewell (Lulu Wang)
            505600,  // Booksmart (Olivia Wilde)
            1359,    // American Psycho (Mary Harron)
            9603,    // Clueless (Amy Heckerling)
            2280,    // Big (Penny Marshall)
    };

    /** Best Picture winners, newest first. TMDB ids, checked with TMDB search on 2026-12-26. */
    private static final int[] AWARD_WINNERS = {
            1064213, // Anora
            872585,  // Oppenheimer
            545611,  // Everything Everywhere All at Once
            776503,  // CODA
            581734,  // Nomadland
            496243,  // Parasite
            490132,  // Green Book
            399055,  // The Shape of Water
            376867,  // Moonlight
            314365,  // Spotlight
            194662,  // Birdman
            76203,   // 12 Years a Slave
            68734,   // Argo
            74643,   // The Artist
            45269,   // The King's Speech
            12162,   // The Hurt Locker
            12405,   // Slumdog Millionaire
            6977,    // No Country for Old Men
            1422,    // The Departed
            1640,    // Crash
            70,      // Million Dollar Baby
            122,     // The Return of the King
            1574,    // Chicago
            453,     // A Beautiful Mind
            98,      // Gladiator
    };

    static final int GENRE_DRAMA = 18;
    static final int GENRE_COMEDY = 35;
    private static final int GENRE_SCI_FI = 878;
    /** TV genres kept out of the TV lists: kids, news, reality, soap and talk. */
    static final String TV_EXCLUDED_GENRES = "10762,10763,10764,10766,10767";
    /** Any way of watching at home; keeps cinema-only titles out. */
    static final String STREAMABLE = "flatrate|free|ads|rent|buy";
    static final String FREE_OFFERS = "free|ads";
    /** TMDB release types 4 (digital) and 5 (physical). */
    private static final String HOME_RELEASES = "4|5";
    static final String BY_POPULARITY = "popularity.desc";
    private static final String BY_RATING = "vote_average.desc";
    private static final int NEW_RELEASE_DAYS = 90;
    private static final int RECENTLY_ADDED_DAYS = 45;
    private static final int SHOWCASE_MIN_VOTES = 50;

    private static final String GENRE_PREFIX = "genre:";
    private static final String MOVIE_GENRE_PREFIX = GENRE_PREFIX + "movie:";
    private static final String TV_GENRE_PREFIX = GENRE_PREFIX + "tv:";

    // Featured collection ids (DiscoverRepository builds them from the names).
    private static final String COLLECTION_SCI_FI = "best-sci-fi";
    private static final String COLLECTION_FEMALE_DIRECTORS = "female-directors";
    private static final String COLLECTION_80S = "1980s-movies";
    private static final String COLLECTION_AWARD_WINNERS = "award-winners";

    /** Movie genres as browse cards; "Action & Adventure" covers both TMDB genres. */
    private static final List<MediaCollection> MOVIE_GENRES = Collections.unmodifiableList(
            Arrays.asList(
                    genre(false, "28|12", "Action & Adventure", "#A57C4C"),
                    genre(false, "16", "Animation", "#3F8FC7"),
                    genre(false, "35", "Comedy", "#C4A43A"),
                    genre(false, "80", "Crime", "#6B5D86"),
                    genre(false, "99", "Documentary", "#4E8C6A"),
                    genre(false, "18", "Drama", "#9B5C5C"),
                    genre(false, "10751", "Family", "#B07B45"),
                    genre(false, "14", "Fantasy", "#7A5FB0"),
                    genre(false, "36", "History", "#8A7356"),
                    genre(false, "27", "Horror", "#7E3B3B"),
                    genre(false, "10402", "Music", "#A88E52"),
                    genre(false, "9648", "Mystery", "#4F6C8C"),
                    genre(false, "10749", "Romance", "#C26F7D"),
                    genre(false, "878", "Science Fiction", "#B9636B"),
                    genre(false, "53", "Thriller", "#5C6F7E"),
                    genre(false, "10752", "War", "#6E7451"),
                    genre(false, "37", "Western", "#A86B3D")));

    private static final List<MediaCollection> TV_GENRES = Collections.unmodifiableList(
            Arrays.asList(
                    genre(true, "10759", "Action & Adventure", "#A57C4C"),
                    genre(true, "16", "Animation", "#3F8FC7"),
                    genre(true, "35", "Comedy", "#C4A43A"),
                    genre(true, "80", "Crime", "#6B5D86"),
                    genre(true, "99", "Documentary", "#4E8C6A"),
                    genre(true, "18", "Drama", "#9B5C5C"),
                    genre(true, "10751", "Family", "#B07B45"),
                    genre(true, "10762", "Kids", "#3FA3A0"),
                    genre(true, "9648", "Mystery", "#4F6C8C"),
                    genre(true, "10764", "Reality", "#B0715A"),
                    genre(true, "10765", "Sci-Fi & Fantasy", "#7A5FB0"),
                    genre(true, "10768", "War & Politics", "#6E7451"),
                    genre(true, "37", "Western", "#A86B3D")));

    private TmdbQueries() {
    }

    // region Discover rows

    /** The list behind a Discover row; its first page is the row itself. */
    @NonNull
    public static BrowseQuery rail(@NonNull DiscoverRail rail, @NonNull String region) {
        String today = LocalDate.now().toString();
        String newSince = LocalDate.now().minusDays(NEW_RELEASE_DAYS).toString();
        switch (rail) {
            case POPULAR_MOVIES:
                return BrowseQuery.discover(BrowseQuery.Scope.MOVIES,
                        streamable(region).set("vote_count.gte", 50).params, null, false);
            case NEW_TV_SHOWS:
                return BrowseQuery.discover(BrowseQuery.Scope.TV, null,
                        streamable(region)
                                .set("first_air_date.gte", newSince)
                                .set("first_air_date.lte", today)
                                .set("vote_count.gte", 10)
                                .set("without_genres", TV_EXCLUDED_GENRES).params, false);
            case TRENDING_TV_SHOWS:
                return BrowseQuery.trending(BrowseQuery.Scope.TV);
            case NEW_MOVIES:
                return BrowseQuery.discover(BrowseQuery.Scope.MOVIES,
                        streamable(region)
                                .set("region", region)
                                .set("with_release_type", HOME_RELEASES)
                                .set("release_date.gte", newSince)
                                .set("release_date.lte", today)
                                .set("vote_count.gte", 10).params, null, false);
            case POPULAR_TV_SHOWS:
                return BrowseQuery.discover(BrowseQuery.Scope.TV, null,
                        streamable(region)
                                .set("vote_count.gte", 100)
                                .set("without_genres", TV_EXCLUDED_GENRES).params, false);
            case TRENDING_MOVIES:
                return BrowseQuery.trending(BrowseQuery.Scope.MOVIES);
            case OSCAR_NOMINEES:
                return BrowseQuery.fixedMovies(OSCAR_NOMINEES_2025);
            case DRAMA:
                return acclaimed(GENRE_DRAMA, region);
            case COMEDY:
            default:
                return acclaimed(GENRE_COMEDY, region);
        }
    }

    /** Best-rated well-known movies and shows of one genre. */
    private static BrowseQuery acclaimed(int genre, String region) {
        return BrowseQuery.discover(BrowseQuery.Scope.BOTH,
                streamable(region)
                        .set("sort_by", BY_RATING)
                        .set("vote_count.gte", 2000)
                        .set("with_genres", genre).params,
                streamable(region)
                        .set("sort_by", BY_RATING)
                        .set("vote_count.gte", 500)
                        .set("with_genres", genre)
                        .set("without_genres", TV_EXCLUDED_GENRES).params,
                false);
    }

    // endregion

    // region Browse links

    @NonNull
    public static BrowseQuery allMovies(@NonNull String region) {
        return BrowseQuery.discover(BrowseQuery.Scope.MOVIES,
                streamable(region).set("vote_count.gte", 10).params, null, true);
    }

    @NonNull
    public static BrowseQuery allTv(@NonNull String region) {
        return BrowseQuery.discover(BrowseQuery.Scope.TV, null,
                streamable(region)
                        .set("vote_count.gte", 10)
                        .set("without_genres", TV_EXCLUDED_GENRES).params, true);
    }

    /**
     * "Added in Past 45 Days". TMDB doesn't know when a title joined a service, so this uses
     * titles released for home viewing (movies) or first aired (shows) in that window.
     */
    @NonNull
    public static BrowseQuery recentlyAdded(@NonNull String region) {
        String today = LocalDate.now().toString();
        String since = LocalDate.now().minusDays(RECENTLY_ADDED_DAYS).toString();
        return BrowseQuery.discover(BrowseQuery.Scope.BOTH,
                streamable(region)
                        .set("region", region)
                        .set("with_release_type", HOME_RELEASES)
                        .set("release_date.gte", since)
                        .set("release_date.lte", today).params,
                streamable(region)
                        .set("first_air_date.gte", since)
                        .set("first_air_date.lte", today)
                        .set("without_genres", TV_EXCLUDED_GENRES).params,
                false);
    }

    // endregion

    // region Genres and collections

    /** Genre cards for the top of All Movies / All TV / Recently Added. */
    @NonNull
    public static List<MediaCollection> genresFor(@NonNull BrowseQuery.Scope scope) {
        return scope == BrowseQuery.Scope.TV ? TV_GENRES : MOVIE_GENRES;
    }

    /** The browse card for one of a title's genres (e.g. on the details screen), or null. */
    @Nullable
    public static MediaCollection genreCard(boolean tv, @NonNull Genre genre) {
        for (MediaCollection card : tv ? TV_GENRES : MOVIE_GENRES) {
            for (String id : genreIds(card.getId())) {
                if (id.equals(String.valueOf(genre.id))) {
                    return card;
                }
            }
        }
        return null;
    }

    /** The list behind a genre card or a Featured Collection. */
    @NonNull
    public static BrowseQuery forCollection(@NonNull MediaCollection collection,
                                            @NonNull String region) {
        String id = collection.getId();
        if (id.startsWith(MOVIE_GENRE_PREFIX)) {
            return BrowseQuery.discover(BrowseQuery.Scope.MOVIES,
                    streamable(region)
                            .set("vote_count.gte", 10)
                            .set("with_genres", id.substring(MOVIE_GENRE_PREFIX.length())).params,
                    null, false);
        }
        if (id.startsWith(TV_GENRE_PREFIX)) {
            String genres = id.substring(TV_GENRE_PREFIX.length());
            Params tv = streamable(region).set("vote_count.gte", 10).set("with_genres", genres);
            if (!genres.contains("10762") && !genres.contains("10764")) {
                tv.set("without_genres", TV_EXCLUDED_GENRES);
            }
            return BrowseQuery.discover(BrowseQuery.Scope.TV, null, tv.params, false);
        }
        switch (id) {
            case COLLECTION_FEMALE_DIRECTORS:
                return BrowseQuery.fixedMovies(FEMALE_DIRECTORS);
            case COLLECTION_AWARD_WINNERS:
                return BrowseQuery.fixedMovies(AWARD_WINNERS);
            case COLLECTION_80S:
                return BrowseQuery.discover(BrowseQuery.Scope.MOVIES,
                        streamable(region)
                                .set("primary_release_date.gte", "1980-01-01")
                                .set("primary_release_date.lte", "1989-12-31")
                                .set("vote_count.gte", 200).params, null, false);
            case COLLECTION_SCI_FI:
            default:
                return BrowseQuery.discover(BrowseQuery.Scope.MOVIES,
                        streamable(region)
                                .set("sort_by", BY_RATING)
                                .set("vote_count.gte", 1000)
                                .set("with_genres", GENRE_SCI_FI).params, null, false);
        }
    }

    /** More titles of one genre, for the details screen's "More X Movies" row. */
    @NonNull
    public static BrowseQuery moreOfGenre(boolean tv, int genreId, @NonNull String region) {
        Params params = streamable(region).set("vote_count.gte", 50).set("with_genres", genreId);
        return tv ? BrowseQuery.discover(BrowseQuery.Scope.TV, null, params.params, false)
                : BrowseQuery.discover(BrowseQuery.Scope.MOVIES, params.params, null, false);
    }

    // endregion

    // region Services

    /** Popular titles on one service; for the free bundle, anything free or free with ads. */
    @Nullable
    public static BrowseQuery service(@NonNull StreamingService service, @NonNull String region) {
        Params params = new Params()
                .set("watch_region", region)
                .set("sort_by", BY_POPULARITY)
                .set("vote_count.gte", SHOWCASE_MIN_VOTES);
        if (service.isFreeBundle()) {
            params.set("with_watch_monetization_types", FREE_OFFERS);
        } else {
            List<Integer> providerIds = TmdbProviders.providerIds(service.getName());
            if (providerIds.isEmpty()) {
                return null;
            }
            params.set("with_watch_providers", TextUtils.join("|", providerIds));
        }
        return BrowseQuery.discover(BrowseQuery.Scope.BOTH, params.params,
                new Params().setAll(params).set("without_genres", TV_EXCLUDED_GENRES).params,
                false);
    }

    /**
     * Titles on any of the user's services (Roulette, Search Party). With no mapped services,
     * anything streamable in the country.
     */
    @NonNull
    public static BrowseQuery onServices(@NonNull BrowseQuery.Scope scope,
                                         @NonNull Collection<Integer> providerIds,
                                         @NonNull String region) {
        Params movie = streamable(region).set("vote_count.gte", 100);
        Params tv = streamable(region).set("vote_count.gte", 50)
                .set("without_genres", TV_EXCLUDED_GENRES);
        if (!providerIds.isEmpty()) {
            String ids = TextUtils.join("|", providerIds);
            movie.set("with_watch_providers", ids);
            tv.set("with_watch_providers", ids);
        }
        return BrowseQuery.discover(scope,
                scope == BrowseQuery.Scope.TV ? null : movie.params,
                scope == BrowseQuery.Scope.MOVIES ? null : tv.params,
                false);
    }

    // endregion

    // region Helpers

    private static Params streamable(String region) {
        return new Params()
                .set("watch_region", region)
                .set("with_watch_monetization_types", STREAMABLE)
                .set("sort_by", BY_POPULARITY);
    }

    private static MediaCollection genre(boolean tv, String ids, String name, String tintHex) {
        return new MediaCollection((tv ? TV_GENRE_PREFIX : MOVIE_GENRE_PREFIX) + ids, name,
                Color.parseColor(tintHex));
    }

    private static List<String> genreIds(String collectionId) {
        int start = collectionId.lastIndexOf(':');
        if (start < 0) {
            return Collections.emptyList();
        }
        return new ArrayList<>(Arrays.asList(collectionId.substring(start + 1).split("\\|")));
    }

    /** TMDB query parameters. */
    static final class Params {
        final Map<String, String> params = new HashMap<>();

        Params set(String key, Object value) {
            params.put(key, String.valueOf(value));
            return this;
        }

        Params setAll(Params other) {
            params.putAll(other.params);
            return this;
        }
    }

    // endregion
}
