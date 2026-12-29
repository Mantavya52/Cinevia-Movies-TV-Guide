package com.example.reelgood.notifications;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.dto.TmdbDetails;
import com.example.reelgood.data.remote.dto.TmdbWatchProviders;
import com.example.reelgood.data.repository.LibraryRepository;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.data.repository.WatchOptions;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

import retrofit2.Response;

/**
 * Daily background check (the app has no server to push from):
 * - a tracked show has a newly aired episode -> "New Episode" notification;
 * - a To See movie became available on the user's services -> "To See Movie Available".
 * The first check of each title only records its state, so nothing old is announced.
 */
public class UpdatesWorker extends Worker {

    private static final String WORK_NAME = "daily-updates";
    /** An episode older than this when first noticed isn't announced as new. */
    private static final int NEW_EPISODE_DAYS = 3;

    public UpdatesWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    /** Schedules the daily check once; later calls keep the existing schedule. */
    public static void schedule(@NonNull Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(UpdatesWorker.class,
                1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP, request);
    }

    @NonNull
    @Override
    public Result doWork() {
        UserPreferences prefs = UserPreferences.getInstance();
        if (!prefs.isOnboarded()) {
            return Result.success();
        }
        LibraryRepository library = LibraryRepository.getInstance();
        SelectionRepository selection = SelectionRepository.getInstance();
        TmdbApiService api = RetrofitClient.getApiService();
        String region = selection.getRegion();
        List<StreamingService> picked = selection.getServices();

        int failures = 0;
        int checks = 0;
        for (LibraryEntry entry : library.getAll()) {
            try {
                if (entry.isTv() && entry.isTracked() && prefs.isPushNewEpisode()) {
                    checks++;
                    checkEpisodes(api, library, entry);
                } else if (!entry.isTv() && entry.isToSee() && !entry.isSeen()
                        && prefs.isPushToSee()) {
                    checks++;
                    checkAvailability(api, library, entry, region, picked);
                }
            } catch (IOException e) {
                failures++;
            }
        }
        return checks > 0 && failures == checks ? Result.retry() : Result.success();
    }

    private void checkEpisodes(TmdbApiService api, LibraryRepository library, LibraryEntry entry)
            throws IOException {
        Response<TmdbDetails> response = api.details(TmdbApiService.TV, entry.getTmdbId(), null)
                .execute();
        TmdbDetails show = response.body();
        if (!response.isSuccessful() || show == null) {
            throw new IOException("HTTP " + response.code());
        }
        TmdbDetails.Episode last = show.getLastEpisodeToAir();
        if (last == null) {
            return;
        }
        String key = EpisodeInfo.keyOf(last.getSeasonNumber(), last.getEpisodeNumber());
        String notified = entry.getNotifiedEpisode();
        if (key.equals(notified)) {
            return;
        }
        LocalDate aired = EpisodeInfo.parseDate(last.getAirDate());
        boolean fresh = aired != null && !aired.isBefore(LocalDate.now().minusDays(NEW_EPISODE_DAYS));
        if (notified != null && fresh) {
            Context context = ContextCompat.getContextForLanguage(getApplicationContext());
            Notifications.show(context, entry.toMediaItem(),
                    context.getString(R.string.notification_new_episode_title, entry.getTitle()),
                    context.getString(R.string.notification_new_episode_text,
                            last.getSeasonNumber(), last.getEpisodeNumber()));
        }
        library.updateExisting(entry.getKey(), e -> e.setNotifiedEpisode(key));
    }

    private void checkAvailability(TmdbApiService api, LibraryRepository library,
                                   LibraryEntry entry, String region,
                                   List<StreamingService> picked) throws IOException {
        Response<TmdbWatchProviders> response =
                api.watchProviders(TmdbApiService.MOVIE, entry.getTmdbId()).execute();
        TmdbWatchProviders providers = response.body();
        if (!response.isSuccessful() || providers == null) {
            throw new IOException("HTTP " + response.code());
        }
        boolean available = WatchOptions.isOnServices(providers.getRegion(region), picked);
        Boolean before = entry.getAvailableOnServices();
        if (before != null && !before && available) {
            Context context = ContextCompat.getContextForLanguage(getApplicationContext());
            Notifications.show(context, entry.toMediaItem(),
                    context.getString(R.string.notification_available_title),
                    context.getString(R.string.notification_available_text, entry.getTitle()));
        }
        if (before == null || before != available) {
            library.updateExisting(entry.getKey(), e -> e.setAvailableOnServices(available));
        }
    }
}
