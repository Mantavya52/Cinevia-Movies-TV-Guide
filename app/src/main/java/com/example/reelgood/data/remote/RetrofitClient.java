package com.example.reelgood.data.remote;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.BuildConfig;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Cache;
import okhttp3.CacheControl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton Retrofit client for TMDB.
 *
 * Requests go to the ReelGood Cloudflare Worker (BuildConfig.TMDB_BASE_URL), which adds
 * the TMDB API key server-side, so the app itself never holds the key.
 * Answers are kept in an on-phone HTTP cache for as long as the Worker allows, and when the
 * phone is offline the last copy (up to a week old) is shown instead of an error.
 */
public final class RetrofitClient {

    private static final long CACHE_BYTES = 30L * 1024 * 1024;
    private static final int OFFLINE_MAX_STALE_DAYS = 7;

    @Nullable
    private static File cacheDir;
    private static volatile TmdbApiService apiService;

    private RetrofitClient() {
    }

    /** Call once from Application.onCreate so the HTTP cache has a folder. */
    public static void init(@NonNull Context context) {
        cacheDir = new File(context.getApplicationContext().getCacheDir(), "http");
    }

    public static TmdbApiService getApiService() {
        if (apiService == null) {
            synchronized (RetrofitClient.class) {
                if (apiService == null) {
                    OkHttpClient.Builder client = new OkHttpClient.Builder()
                            .addInterceptor(new OfflineFallback());
                    if (cacheDir != null) {
                        client.cache(new Cache(cacheDir, CACHE_BYTES));
                    }
                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(BuildConfig.TMDB_BASE_URL)
                            .client(client.build())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                    apiService = retrofit.create(TmdbApiService.class);
                }
            }
        }
        return apiService;
    }

    /** When the network fails, answers from the cache even if the copy has expired. */
    private static final class OfflineFallback implements Interceptor {
        @NonNull
        @Override
        public Response intercept(@NonNull Chain chain) throws IOException {
            Request request = chain.request();
            try {
                return chain.proceed(request);
            } catch (IOException networkError) {
                if (chain.call().isCanceled()) {
                    throw networkError;
                }
                Request cachedOnly = request.newBuilder()
                        .cacheControl(new CacheControl.Builder()
                                .onlyIfCached()
                                .maxStale(OFFLINE_MAX_STALE_DAYS, TimeUnit.DAYS)
                                .build())
                        .build();
                Response cached = chain.proceed(cachedOnly);
                if (cached.isSuccessful()) {
                    return cached;
                }
                cached.close();
                throw networkError;
            }
        }
    }
}
