package com.example.reelgood.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/**
 * Full details of a movie or TV show, with the parts asked for in append_to_response:
 * credits, watch providers, videos, recommendations and the age rating
 * (release_dates for movies, content_ratings for TV).
 */
public final class TmdbDetails {

    @SerializedName("id")
    private int id;
    @SerializedName("title")
    private String title;
    @SerializedName("name")
    private String name;
    @SerializedName("overview")
    private String overview;
    @SerializedName("poster_path")
    private String posterPath;
    @SerializedName("backdrop_path")
    private String backdropPath;
    @SerializedName("release_date")
    private String releaseDate;
    @SerializedName("first_air_date")
    private String firstAirDate;
    /** Minutes (movies). */
    @SerializedName("runtime")
    private Integer runtime;
    /** Typical episode lengths in minutes (TV). */
    @SerializedName("episode_run_time")
    private List<Integer> episodeRunTime;
    @SerializedName("number_of_seasons")
    private Integer numberOfSeasons;
    @SerializedName("vote_average")
    private double voteAverage;
    @SerializedName("vote_count")
    private int voteCount;
    @SerializedName("popularity")
    private double popularity;
    @SerializedName("genres")
    private List<Genre> genres;
    @SerializedName("seasons")
    private List<Season> seasons;
    @SerializedName("last_episode_to_air")
    private Episode lastEpisodeToAir;
    @SerializedName("next_episode_to_air")
    private Episode nextEpisodeToAir;
    /** Creators of a TV show; TMDB leaves them out of the crew list. */
    @SerializedName("created_by")
    private List<CrewMember> createdBy;
    @SerializedName("credits")
    private Credits credits;
    @SerializedName("watch/providers")
    private TmdbWatchProviders watchProviders;
    @SerializedName("videos")
    private Videos videos;
    @SerializedName("recommendations")
    private TmdbPage<TmdbMedia> recommendations;
    @SerializedName("release_dates")
    private ReleaseDates releaseDates;
    @SerializedName("content_ratings")
    private ContentRatings contentRatings;

    public int getId() {
        return id;
    }

    @Nullable
    public String getTitle() {
        return title;
    }

    @Nullable
    public String getName() {
        return name;
    }

    @Nullable
    public String getOverview() {
        return overview;
    }

    @Nullable
    public String getPosterPath() {
        return posterPath;
    }

    @Nullable
    public String getBackdropPath() {
        return backdropPath;
    }

    @Nullable
    public String getReleaseDate() {
        return releaseDate;
    }

    @Nullable
    public String getFirstAirDate() {
        return firstAirDate;
    }

    @Nullable
    public Integer getRuntime() {
        return runtime;
    }

    @NonNull
    public List<Integer> getEpisodeRunTime() {
        return orEmpty(episodeRunTime);
    }

    @Nullable
    public Integer getNumberOfSeasons() {
        return numberOfSeasons;
    }

    public double getVoteAverage() {
        return voteAverage;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public double getPopularity() {
        return popularity;
    }

    @NonNull
    public List<Genre> getGenres() {
        return orEmpty(genres);
    }

    @NonNull
    public List<Season> getSeasons() {
        return orEmpty(seasons);
    }

    @Nullable
    public Episode getLastEpisodeToAir() {
        return lastEpisodeToAir;
    }

    @Nullable
    public Episode getNextEpisodeToAir() {
        return nextEpisodeToAir;
    }

    @NonNull
    public List<CastMember> getCast() {
        return credits != null ? orEmpty(credits.cast) : Collections.emptyList();
    }

    @NonNull
    public List<CrewMember> getCreators() {
        return orEmpty(createdBy);
    }

    @NonNull
    public List<CrewMember> getCrew() {
        return credits != null ? orEmpty(credits.crew) : Collections.emptyList();
    }

    @Nullable
    public TmdbWatchProviders getWatchProviders() {
        return watchProviders;
    }

    @NonNull
    public List<Video> getVideos() {
        return videos != null ? orEmpty(videos.results) : Collections.emptyList();
    }

    @NonNull
    public List<TmdbMedia> getRecommendations() {
        return recommendations != null ? recommendations.getResults() : Collections.emptyList();
    }

    /** Age rating for {@code region} ("PG-13", "TV-MA"), or null when TMDB has none. */
    @Nullable
    public String getCertification(@NonNull String region) {
        if (releaseDates != null) {
            for (ReleaseCountry country : orEmpty(releaseDates.results)) {
                if (region.equals(country.region)) {
                    for (ReleaseDate date : orEmpty(country.dates)) {
                        if (date.certification != null && !date.certification.isEmpty()) {
                            return date.certification;
                        }
                    }
                }
            }
        }
        if (contentRatings != null) {
            for (ContentRating rating : orEmpty(contentRatings.results)) {
                if (region.equals(rating.region) && rating.rating != null
                        && !rating.rating.isEmpty()) {
                    return rating.rating;
                }
            }
        }
        return null;
    }

    private static <T> List<T> orEmpty(@Nullable List<T> list) {
        return list != null ? list : Collections.<T>emptyList();
    }

    public static final class Genre {
        @SerializedName("id")
        private int id;
        @SerializedName("name")
        private String name;

        public int getId() {
            return id;
        }

        @Nullable
        public String getName() {
            return name;
        }
    }

    public static final class Season {
        @SerializedName("season_number")
        private int seasonNumber;
        @SerializedName("name")
        private String name;
        @SerializedName("episode_count")
        private int episodeCount;
        @SerializedName("air_date")
        private String airDate;

        public int getSeasonNumber() {
            return seasonNumber;
        }

        @Nullable
        public String getName() {
            return name;
        }

        public int getEpisodeCount() {
            return episodeCount;
        }

        @Nullable
        public String getAirDate() {
            return airDate;
        }
    }

    public static final class Episode {
        @SerializedName("season_number")
        private int seasonNumber;
        @SerializedName("episode_number")
        private int episodeNumber;
        @SerializedName("name")
        private String name;
        @SerializedName("air_date")
        private String airDate;
        @SerializedName("overview")
        private String overview;
        @SerializedName("still_path")
        private String stillPath;
        @SerializedName("runtime")
        private Integer runtime;

        public int getSeasonNumber() {
            return seasonNumber;
        }

        public int getEpisodeNumber() {
            return episodeNumber;
        }

        @Nullable
        public String getName() {
            return name;
        }

        @Nullable
        public String getAirDate() {
            return airDate;
        }

        @Nullable
        public String getOverview() {
            return overview;
        }

        @Nullable
        public String getStillPath() {
            return stillPath;
        }

        @Nullable
        public Integer getRuntime() {
            return runtime;
        }
    }

    public static final class CastMember {
        @SerializedName("id")
        private int id;
        @SerializedName("name")
        private String name;
        @SerializedName("character")
        private String character;
        @SerializedName("profile_path")
        private String profilePath;

        public int getId() {
            return id;
        }

        @Nullable
        public String getName() {
            return name;
        }

        @Nullable
        public String getCharacter() {
            return character;
        }

        @Nullable
        public String getProfilePath() {
            return profilePath;
        }
    }

    public static final class CrewMember {
        @SerializedName("id")
        private int id;
        @SerializedName("name")
        private String name;
        @SerializedName("job")
        private String job;
        @SerializedName("profile_path")
        private String profilePath;

        public int getId() {
            return id;
        }

        @Nullable
        public String getName() {
            return name;
        }

        @Nullable
        public String getJob() {
            return job;
        }

        @Nullable
        public String getProfilePath() {
            return profilePath;
        }
    }

    public static final class Video {
        @SerializedName("key")
        private String key;
        @SerializedName("site")
        private String site;
        @SerializedName("type")
        private String type;
        @SerializedName("official")
        private boolean official;

        @Nullable
        public String getKey() {
            return key;
        }

        @Nullable
        public String getSite() {
            return site;
        }

        @Nullable
        public String getType() {
            return type;
        }

        public boolean isOfficial() {
            return official;
        }
    }

    private static final class Credits {
        @SerializedName("cast")
        List<CastMember> cast;
        @SerializedName("crew")
        List<CrewMember> crew;
    }

    private static final class Videos {
        @SerializedName("results")
        List<Video> results;
    }

    private static final class ReleaseDates {
        @SerializedName("results")
        List<ReleaseCountry> results;
    }

    private static final class ReleaseCountry {
        @SerializedName("iso_3166_1")
        String region;
        @SerializedName("release_dates")
        List<ReleaseDate> dates;
    }

    private static final class ReleaseDate {
        @SerializedName("certification")
        String certification;
    }

    private static final class ContentRatings {
        @SerializedName("results")
        List<ContentRating> results;
    }

    private static final class ContentRating {
        @SerializedName("iso_3166_1")
        String region;
        @SerializedName("rating")
        String rating;
    }
}
