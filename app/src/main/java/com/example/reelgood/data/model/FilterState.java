package com.example.reelgood.data.model;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.time.LocalDate;

/** Ranges picked in the "Filters" panel: Reelgood Score (0-100) and release year. */
public final class FilterState implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 100;
    public static final int MIN_YEAR = 1900;

    private final int minScore;
    private final int maxScore;
    private final int minYear;
    private final int maxYear;

    public FilterState(int minScore, int maxScore, int minYear, int maxYear) {
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.minYear = minYear;
        this.maxYear = maxYear;
    }

    /** No filtering: the full score and year ranges. */
    @NonNull
    public static FilterState any() {
        return new FilterState(MIN_SCORE, MAX_SCORE, MIN_YEAR, maxYearLimit());
    }

    /** Next year, so announced titles can be included. */
    public static int maxYearLimit() {
        return LocalDate.now().getYear() + 1;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public int getMinYear() {
        return minYear;
    }

    public int getMaxYear() {
        return maxYear;
    }

    public boolean filtersScore() {
        return minScore > MIN_SCORE || maxScore < MAX_SCORE;
    }

    public boolean filtersYear() {
        return minYear > MIN_YEAR || maxYear < maxYearLimit();
    }

    /** True when a title with this score and year passes (unknown values pass). */
    public boolean accepts(Integer score, Integer year) {
        if (filtersScore() && score != null && (score < minScore || score > maxScore)) {
            return false;
        }
        return !filtersYear() || year == null || (year >= minYear && year <= maxYear);
    }
}
