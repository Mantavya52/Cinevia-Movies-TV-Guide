package com.example.reelgood.data.model;

import androidx.annotation.StringRes;

import com.example.reelgood.R;

/** Orders offered by the "Sort By" panel. */
public enum SortOption {
    DEFAULT(R.string.sort_default),
    MOST_POPULAR(R.string.sort_most_popular),
    NEWEST(R.string.sort_newest),
    ALPHABETICAL(R.string.sort_alphabetical),
    BEST_SCORE(R.string.sort_best_score);

    @StringRes
    private final int labelRes;

    SortOption(@StringRes int labelRes) {
        this.labelRes = labelRes;
    }

    @StringRes
    public int getLabelRes() {
        return labelRes;
    }
}
