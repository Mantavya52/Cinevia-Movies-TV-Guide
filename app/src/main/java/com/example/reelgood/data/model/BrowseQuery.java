package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * What a browse list shows (All Movies, a genre, a Discover row's "View All", ...).
 * Built by TmdbQueries and passed to the browse screen, so it is Serializable.
 */
public final class BrowseQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Which kinds of titles the list mixes. */
    public enum Scope { MOVIES, TV, BOTH }

    /** Where the titles come from. Only DISCOVER lists can be sorted and filtered by TMDB. */
    public enum Kind { DISCOVER, TRENDING, FIXED }

    private final Kind kind;
    private final Scope scope;
    private final HashMap<String, String> movieFilters;
    private final HashMap<String, String> tvFilters;
    private final int[] fixedMovieIds;
    private final boolean showGenres;

    private BrowseQuery(Kind kind, Scope scope, @Nullable Map<String, String> movieFilters,
                        @Nullable Map<String, String> tvFilters, @Nullable int[] fixedMovieIds,
                        boolean showGenres) {
        this.kind = kind;
        this.scope = scope;
        this.movieFilters = movieFilters != null ? new HashMap<>(movieFilters) : new HashMap<>();
        this.tvFilters = tvFilters != null ? new HashMap<>(tvFilters) : new HashMap<>();
        this.fixedMovieIds = fixedMovieIds != null ? fixedMovieIds.clone() : new int[0];
        this.showGenres = showGenres;
    }

    /** TMDB discover lists; filters include the default sort_by. Pass null for an unused type. */
    @NonNull
    public static BrowseQuery discover(@NonNull Scope scope,
                                       @Nullable Map<String, String> movieFilters,
                                       @Nullable Map<String, String> tvFilters,
                                       boolean showGenres) {
        return new BrowseQuery(Kind.DISCOVER, scope, movieFilters, tvFilters, null, showGenres);
    }

    /** TMDB's weekly trending list for movies or TV. */
    @NonNull
    public static BrowseQuery trending(@NonNull Scope scope) {
        return new BrowseQuery(Kind.TRENDING, scope, null, null, null, false);
    }

    /** A hand-picked list of movies (by TMDB id), shown in this order. */
    @NonNull
    public static BrowseQuery fixedMovies(@NonNull int[] movieIds) {
        return new BrowseQuery(Kind.FIXED, Scope.MOVIES, null, null, movieIds, false);
    }

    @NonNull
    public Kind getKind() {
        return kind;
    }

    @NonNull
    public Scope getScope() {
        return scope;
    }

    @NonNull
    public Map<String, String> getMovieFilters() {
        return Collections.unmodifiableMap(movieFilters);
    }

    @NonNull
    public Map<String, String> getTvFilters() {
        return Collections.unmodifiableMap(tvFilters);
    }

    @NonNull
    public int[] getFixedMovieIds() {
        return fixedMovieIds.clone();
    }

    /** True for All Movies / All TV / Recently Added, which start with the genre cards. */
    public boolean showsGenres() {
        return showGenres;
    }

    /** Sort and Filters are offered only where TMDB can do them. */
    public boolean isSortable() {
        return kind == Kind.DISCOVER;
    }
}
