package com.example.reelgood.data.remote;

import com.example.reelgood.data.remote.dto.TmdbDetails;
import com.example.reelgood.data.remote.dto.TmdbMedia;
import com.example.reelgood.data.remote.dto.TmdbPage;
import com.example.reelgood.data.remote.dto.TmdbPerson;
import com.example.reelgood.data.remote.dto.TmdbPersonDetails;
import com.example.reelgood.data.remote.dto.TmdbSeason;
import com.example.reelgood.data.remote.dto.TmdbWatchProviders;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * TMDB endpoints, called through the ReelGood Worker. No api_key parameter: the Worker adds it.
 */
public interface TmdbApiService {

    String MOVIE = "movie";
    String TV = "tv";

    /** Extra parts loaded with a movie's details. */
    String MOVIE_EXTRAS = "credits,watch/providers,videos,recommendations,release_dates";
    /** Extra parts loaded with a TV show's details. */
    String TV_EXTRAS = "credits,watch/providers,videos,recommendations,content_ratings";

    /** type = {@link #MOVIE} or {@link #TV}; window = "day" or "week". */
    @GET("trending/{type}/{window}")
    Call<TmdbPage<TmdbMedia>> trending(@Path("type") String type, @Path("window") String window,
                                       @Query("page") int page);

    /**
     * type = {@link #MOVIE} or {@link #TV}. Filters are TMDB's discover parameters,
     * e.g. sort_by, with_genres, watch_region, with_watch_monetization_types, page.
     */
    @GET("discover/{type}")
    Call<TmdbPage<TmdbMedia>> discover(@Path("type") String type,
                                       @QueryMap Map<String, String> filters);

    @GET("movie/{id}")
    Call<TmdbMedia> movie(@Path("id") int id);

    @GET("person/popular")
    Call<TmdbPage<TmdbPerson>> popularPeople();

    /** type = {@link #MOVIE} or {@link #TV}. Offers for every country. */
    @GET("{type}/{id}/watch/providers")
    Call<TmdbWatchProviders> watchProviders(@Path("type") String type, @Path("id") int id);

    /** type = {@link #MOVIE} or {@link #TV}; extras = {@link #MOVIE_EXTRAS} or {@link #TV_EXTRAS}. */
    @GET("{type}/{id}")
    Call<TmdbDetails> details(@Path("type") String type, @Path("id") int id,
                              @Query("append_to_response") String extras);

    @GET("tv/{id}/season/{season}")
    Call<TmdbSeason> season(@Path("id") int tvId, @Path("season") int seasonNumber);

    @GET("person/{id}?append_to_response=combined_credits")
    Call<TmdbPersonDetails> person(@Path("id") int personId);

    /** Movies, shows and people in one list; each result's media_type tells them apart. */
    @GET("search/multi")
    Call<TmdbPage<TmdbMedia>> searchMulti(@Query("query") String query, @Query("page") int page);

    @GET("search/person")
    Call<TmdbPage<TmdbPerson>> searchPeople(@Query("query") String query, @Query("page") int page);
}
