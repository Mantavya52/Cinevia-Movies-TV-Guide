package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * What the user saved about one title (stored on the phone as JSON).
 * Only LibraryRepository changes entries, and it always changes a copy, so entries handed
 * to screens never change under them.
 */
public final class LibraryEntry {

    private String key;
    private int tmdbId;
    private boolean tv;
    private String title;
    private String posterPath;
    private Integer score;
    private Integer year;

    /** Movie marked "To See". */
    private boolean toSee;
    /** TV show being tracked. */
    private boolean tracked;
    private boolean seen;
    /** 1-5 stars, 0 = not rated. */
    private int rating;
    private long addedAt;
    /** Watched episodes as "season:episode" keys. */
    private Set<String> watchedEpisodes;

    // Bookkeeping for the daily notification check.
    /** Last episode the user was told about ("season:episode"). */
    private String notifiedEpisode;
    /** Whether a To See movie was on the user's services at the last check (null = never checked). */
    private Boolean availableOnServices;

    /** Gson needs a no-argument constructor. */
    @SuppressWarnings("unused")
    private LibraryEntry() {
    }

    public LibraryEntry(@NonNull MediaItem item, long now) {
        key = item.getKey();
        tmdbId = item.getTmdbId();
        tv = item.isTvShow();
        addedAt = now;
        updateFrom(item);
    }

    @NonNull
    public LibraryEntry copy() {
        LibraryEntry copy = new LibraryEntry();
        copy.key = key;
        copy.tmdbId = tmdbId;
        copy.tv = tv;
        copy.title = title;
        copy.posterPath = posterPath;
        copy.score = score;
        copy.year = year;
        copy.toSee = toSee;
        copy.tracked = tracked;
        copy.seen = seen;
        copy.rating = rating;
        copy.addedAt = addedAt;
        copy.watchedEpisodes = watchedEpisodes != null ? new HashSet<>(watchedEpisodes) : null;
        copy.notifiedEpisode = notifiedEpisode;
        copy.availableOnServices = availableOnServices;
        return copy;
    }

    /** Refreshes the stored title, poster, score and year (keeps them if the item lacks them). */
    public void updateFrom(@NonNull MediaItem item) {
        title = item.getTitle();
        if (item.getPosterPath() != null) {
            posterPath = item.getPosterPath();
        }
        if (item.getScore() != null) {
            score = item.getScore();
        }
        if (item.getYear() != null) {
            year = item.getYear();
        }
    }

    /** The title as a poster card. */
    @NonNull
    public MediaItem toMediaItem() {
        return new MediaItem(tmdbId, tv, title != null ? title : "", posterPath, score, year);
    }

    /** True when nothing is saved any more, so the entry can be dropped. */
    public boolean isEmpty() {
        return !toSee && !tracked && !seen && rating == 0
                && (watchedEpisodes == null || watchedEpisodes.isEmpty());
    }

    @NonNull
    public String getKey() {
        return key;
    }

    public int getTmdbId() {
        return tmdbId;
    }

    public boolean isTv() {
        return tv;
    }

    @NonNull
    public String getTitle() {
        return title != null ? title : "";
    }

    @Nullable
    public Integer getScore() {
        return score;
    }

    @Nullable
    public Integer getYear() {
        return year;
    }

    public boolean isToSee() {
        return toSee;
    }

    public void setToSee(boolean toSee) {
        this.toSee = toSee;
    }

    public boolean isTracked() {
        return tracked;
    }

    public void setTracked(boolean tracked) {
        this.tracked = tracked;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public long getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(long addedAt) {
        this.addedAt = addedAt;
    }

    @NonNull
    public Set<String> getWatchedEpisodes() {
        return watchedEpisodes != null
                ? Collections.unmodifiableSet(watchedEpisodes) : Collections.emptySet();
    }

    public boolean isEpisodeWatched(int season, int episode) {
        return watchedEpisodes != null
                && watchedEpisodes.contains(EpisodeInfo.keyOf(season, episode));
    }

    /** How many episodes of a season are marked seen. */
    public int getWatchedCount(int season) {
        int count = 0;
        for (String episodeKey : getWatchedEpisodes()) {
            if (episodeKey.startsWith(season + ":")) {
                count++;
            }
        }
        return count;
    }

    public void setEpisodeWatched(int season, int episode, boolean watched) {
        if (watchedEpisodes == null) {
            watchedEpisodes = new HashSet<>();
        }
        String episodeKey = EpisodeInfo.keyOf(season, episode);
        if (watched) {
            watchedEpisodes.add(episodeKey);
        } else {
            watchedEpisodes.remove(episodeKey);
        }
    }

    @Nullable
    public String getNotifiedEpisode() {
        return notifiedEpisode;
    }

    public void setNotifiedEpisode(@Nullable String notifiedEpisode) {
        this.notifiedEpisode = notifiedEpisode;
    }

    @Nullable
    public Boolean getAvailableOnServices() {
        return availableOnServices;
    }

    public void setAvailableOnServices(@Nullable Boolean availableOnServices) {
        this.availableOnServices = availableOnServices;
    }
}
