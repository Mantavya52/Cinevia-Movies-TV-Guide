package com.example.reelgood.data.repository;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReferenceArray;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Shared background pool for TMDB loads, with the result handed back on the main thread. */
final class TmdbTasks {

    private static final int THREADS = 4;
    private static final long PARALLEL_TIMEOUT_SECONDS = 30;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(THREADS);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private TmdbTasks() {
    }

    /** Runs {@code task} on the pool and reports the result on the main thread. */
    static <T> void run(@NonNull Callable<T> task, @NonNull LoadCallback<T> callback) {
        EXECUTOR.execute(() -> {
            try {
                T result = task.call();
                MAIN.post(() -> callback.onLoaded(result));
            } catch (Exception e) {
                MAIN.post(() -> callback.onFailed(e));
            }
        });
    }

    @NonNull
    static <T> T execute(@NonNull Call<T> call) throws IOException {
        Response<T> response = call.execute();
        T body = response.body();
        if (!response.isSuccessful() || body == null) {
            throw new IOException("TMDB request failed: HTTP " + response.code());
        }
        return body;
    }

    /**
     * Sends all calls at once (OkHttp runs them in parallel) and waits for them.
     * Keeps their order and skips the ones that failed; only all of them failing is an error.
     */
    @NonNull
    static <T> List<T> executeAll(@NonNull List<Call<T>> calls) throws IOException {
        AtomicReferenceArray<T> results = new AtomicReferenceArray<>(calls.size());
        CountDownLatch done = new CountDownLatch(calls.size());
        for (int i = 0; i < calls.size(); i++) {
            int index = i;
            calls.get(i).enqueue(new Callback<T>() {
                @Override
                public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                    if (response.isSuccessful()) {
                        results.set(index, response.body());
                    }
                    done.countDown();
                }

                @Override
                public void onFailure(@NonNull Call<T> call, @NonNull Throwable error) {
                    done.countDown();
                }
            });
        }
        try {
            if (!done.await(PARALLEL_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                cancelAll(calls);
            }
        } catch (InterruptedException e) {
            cancelAll(calls);
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while loading", e);
        }
        List<T> list = new ArrayList<>();
        for (int i = 0; i < calls.size(); i++) {
            T result = results.get(i);
            if (result != null) {
                list.add(result);
            }
        }
        if (list.isEmpty() && !calls.isEmpty()) {
            throw new IOException("All TMDB requests failed");
        }
        return list;
    }

    /**
     * Like {@link #executeAll} but keeps one slot per call: a failed call leaves null in its
     * place, so results can be matched back to what was asked.
     */
    @NonNull
    static <T> List<T> executeEach(@NonNull List<Call<T>> calls) throws IOException {
        AtomicReferenceArray<T> results = new AtomicReferenceArray<>(calls.size());
        CountDownLatch done = new CountDownLatch(calls.size());
        for (int i = 0; i < calls.size(); i++) {
            int index = i;
            calls.get(i).enqueue(new Callback<T>() {
                @Override
                public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                    if (response.isSuccessful()) {
                        results.set(index, response.body());
                    }
                    done.countDown();
                }

                @Override
                public void onFailure(@NonNull Call<T> call, @NonNull Throwable error) {
                    done.countDown();
                }
            });
        }
        try {
            if (!done.await(PARALLEL_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                cancelAll(calls);
            }
        } catch (InterruptedException e) {
            cancelAll(calls);
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while loading", e);
        }
        List<T> list = new ArrayList<>(calls.size());
        for (int i = 0; i < calls.size(); i++) {
            list.add(results.get(i));
        }
        return list;
    }

    private static <T> void cancelAll(List<Call<T>> calls) {
        for (Call<T> call : calls) {
            call.cancel();
        }
    }
}
