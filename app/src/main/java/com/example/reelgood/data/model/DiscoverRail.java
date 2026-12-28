package com.example.reelgood.data.model;

import androidx.annotation.StringRes;

import com.example.reelgood.R;

/**
 * The poster rows on Discover. DiscoverRepository maps each one to a TMDB query
 * (trending, discover by genre, ...).
 */
public enum DiscoverRail {
    POPULAR_MOVIES(R.string.rail_popular_movies),
    NEW_TV_SHOWS(R.string.rail_new_tv_shows),
    TRENDING_TV_SHOWS(R.string.rail_trending_tv_shows),
    NEW_MOVIES(R.string.rail_new_movies),
    POPULAR_TV_SHOWS(R.string.rail_popular_tv_shows),
    TRENDING_MOVIES(R.string.rail_trending_movies),
    OSCAR_NOMINEES(R.string.rail_oscar_nominees),
    DRAMA(R.string.rail_drama),
    COMEDY(R.string.rail_comedy);

    @StringRes
    private final int titleRes;

    DiscoverRail(@StringRes int titleRes) {
        this.titleRes = titleRes;
    }

    @StringRes
    public int getTitleRes() {
        return titleRes;
    }
}
