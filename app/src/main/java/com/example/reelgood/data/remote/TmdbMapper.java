package com.example.reelgood.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.remote.dto.TmdbDetails;
import com.example.reelgood.data.remote.dto.TmdbMedia;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Turns TMDB answers into the app's models. */
public final class TmdbMapper {

    private TmdbMapper() {
    }

    /** Null for titles without a poster or a name: they would show as empty cards. */
    @Nullable
    public static MediaItem toItem(@NonNull TmdbMedia media, boolean tv) {
        String title = tv ? firstNonEmpty(media.getName(), media.getTitle())
                : firstNonEmpty(media.getTitle(), media.getName());
        String posterPath = media.getPosterPath();
        if (title == null || posterPath == null) {
            return null;
        }
        Integer year = year(tv ? media.getFirstAirDate() : media.getReleaseDate());
        return new MediaItem(media.getId(), tv, title, posterPath,
                score(media.getVoteAverage(), media.getVoteCount()), year);
    }

    /** For mixed lists: uses each result's media_type and skips people. */
    @Nullable
    public static MediaItem toMixedItem(@NonNull TmdbMedia media) {
        String type = media.getMediaType();
        if (TmdbApiService.MOVIE.equals(type)) {
            return toItem(media, false);
        }
        if (TmdbApiService.TV.equals(type)) {
            return toItem(media, true);
        }
        return null;
    }

    /** Up to {@code limit} cards, each title once. */
    @NonNull
    public static List<MediaItem> toItems(@NonNull List<TmdbMedia> results, boolean tv, int limit) {
        List<MediaItem> items = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (TmdbMedia media : results) {
            if (items.size() >= limit) {
                break;
            }
            MediaItem item = toItem(media, tv);
            if (item != null && seen.add(media.getId())) {
                items.add(item);
            }
        }
        return items;
    }

    /** Like {@link #toItems} for lists that mix movies, shows (and people). */
    @NonNull
    public static List<MediaItem> toMixedItems(@NonNull List<TmdbMedia> results, int limit) {
        List<MediaItem> items = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (TmdbMedia media : results) {
            if (items.size() >= limit) {
                break;
            }
            MediaItem item = toMixedItem(media);
            if (item != null && seen.add(item.getKey())) {
                items.add(item);
            }
        }
        return items;
    }

    @Nullable
    public static EpisodeInfo toEpisode(@Nullable TmdbDetails.Episode episode) {
        if (episode == null) {
            return null;
        }
        return new EpisodeInfo(episode.getSeasonNumber(), episode.getEpisodeNumber(),
                episode.getName(), episode.getAirDate(), episode.getStillPath(),
                episode.getOverview());
    }

    /** The app's score: TMDB's user rating out of 100, or null when nobody rated it. */
    @Nullable
    public static Integer score(double voteAverage, int voteCount) {
        return voteCount > 0 ? (int) Math.round(voteAverage * 10) : null;
    }

    /** "1996-11-22" -> 1996. */
    @Nullable
    public static Integer year(@Nullable String date) {
        LocalDate parsed = EpisodeInfo.parseDate(date);
        return parsed != null ? parsed.getYear() : null;
    }

    @Nullable
    public static String firstNonEmpty(@Nullable String first, @Nullable String second) {
        if (first != null && !first.isEmpty()) {
            return first;
        }
        return second != null && !second.isEmpty() ? second : null;
    }

    /** a0, b0, a1, b1, ... up to {@code limit} items, each title once. */
    @NonNull
    public static List<MediaItem> interleave(@NonNull List<MediaItem> first,
                                             @NonNull List<MediaItem> second, int limit) {
        List<MediaItem> list = new ArrayList<>();
        Set<String> keys = new HashSet<>();
        for (int i = 0; list.size() < limit && (i < first.size() || i < second.size()); i++) {
            if (i < first.size() && keys.add(first.get(i).getKey())) {
                list.add(first.get(i));
            }
            if (i < second.size() && list.size() < limit && keys.add(second.get(i).getKey())) {
                list.add(second.get(i));
            }
        }
        return list;
    }
}
