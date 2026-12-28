package com.example.reelgood.data.repository;

import android.util.LruCache;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;

import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.dto.TmdbWatchProviders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Picks the service badge for a title from TMDB's watch providers (JustWatch data).
 * Asked per card as cards appear, so titles nobody scrolls to cost nothing. Answers are kept
 * in memory, and cards asking about the same title share one request. Main thread only.
 */
public final class WatchProviderRepository {

    private static final int CACHE_SIZE = 500;

    private static WatchProviderRepository instance;

    private final TmdbApiService api;
    private final LruCache<String, Choice> cache = new LruCache<>(CACHE_SIZE);
    private final Map<String, List<Consumer<StreamingService>>> waiting = new HashMap<>();

    private WatchProviderRepository() {
        api = RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized WatchProviderRepository getInstance() {
        if (instance == null) {
            instance = new WatchProviderRepository();
        }
        return instance;
    }

    /**
     * Finds where to watch {@code item} in {@code region} and passes the service to show to
     * {@code onFound}, preferring the user's {@code picked} services. Calls back right away when
     * the answer is cached; never calls back when there's nothing to show or the request fails.
     */
    @MainThread
    public void findService(@NonNull MediaItem item, @NonNull String region,
                            @NonNull List<StreamingService> picked,
                            @NonNull Consumer<StreamingService> onFound) {
        String key = region + '|' + signature(picked) + '|' + item.getKey();
        Choice cached = cache.get(key);
        if (cached != null) {
            if (cached.service != null) {
                onFound.accept(cached.service);
            }
            return;
        }
        List<Consumer<StreamingService>> callbacks = waiting.get(key);
        if (callbacks != null) {
            callbacks.add(onFound);
            return;
        }
        callbacks = new ArrayList<>();
        callbacks.add(onFound);
        waiting.put(key, callbacks);

        String type = item.isTvShow() ? TmdbApiService.TV : TmdbApiService.MOVIE;
        api.watchProviders(type, item.getTmdbId()).enqueue(new Callback<TmdbWatchProviders>() {
            @Override
            public void onResponse(@NonNull Call<TmdbWatchProviders> call,
                                   @NonNull Response<TmdbWatchProviders> response) {
                TmdbWatchProviders body = response.body();
                if (response.isSuccessful() && body != null) {
                    StreamingService service = WatchOptions.best(body.getRegion(region), picked);
                    cache.put(key, new Choice(service));
                    deliver(key, service);
                } else {
                    // Not cached, so the next card showing this title asks again.
                    deliver(key, null);
                }
            }

            @Override
            public void onFailure(@NonNull Call<TmdbWatchProviders> call,
                                  @NonNull Throwable error) {
                deliver(key, null);
            }
        });
    }

    private void deliver(String key, @Nullable StreamingService service) {
        List<Consumer<StreamingService>> callbacks = waiting.remove(key);
        if (service == null || callbacks == null) {
            return;
        }
        for (Consumer<StreamingService> callback : callbacks) {
            callback.accept(service);
        }
    }

    private static String signature(List<StreamingService> picked) {
        StringBuilder builder = new StringBuilder();
        for (StreamingService service : picked) {
            builder.append(service.getId()).append(',');
        }
        return builder.toString();
    }

    /** A cached answer; {@code service} is null when there's no badge to show. */
    private static final class Choice {
        @Nullable
        final StreamingService service;

        Choice(@Nullable StreamingService service) {
            this.service = service;
        }
    }
}
