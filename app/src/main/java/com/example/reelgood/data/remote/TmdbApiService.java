package com.example.reelgood.data.remote;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * TMDB endpoints, called through the ReelGood Worker. No api_key parameter: the Worker adds it.
 * Responses are raw JSON for now; typed models get added screen by screen.
 */
public interface TmdbApiService {

    /** type = "movie" or "tv". */
    @GET("trending/{type}/week")
    Call<JsonObject> trending(@Path("type") String type, @Query("page") int page);

    /** type = "movie" or "tv". sortBy e.g. "popularity.desc"; genres comma-separated ids or null. */
    @GET("discover/{type}")
    Call<JsonObject> discover(@Path("type") String type,
                              @Query("sort_by") String sortBy,
                              @Query("with_genres") String genres,
                              @Query("watch_region") String region,
                              @Query("page") int page);

    /** type = "movie" or "tv". Includes cast and streaming options. */
    @GET("{type}/{id}?append_to_response=credits,watch/providers")
    Call<JsonObject> details(@Path("type") String type, @Path("id") int id);

    @GET("search/multi")
    Call<JsonObject> search(@Query("query") String query, @Query("page") int page);
}
