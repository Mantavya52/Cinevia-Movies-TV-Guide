package com.example.reelgood;

import android.app.Application;

import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.repository.LibraryRepository;
import com.example.reelgood.notifications.Notifications;
import com.example.reelgood.notifications.UpdatesWorker;

/** Sets up the on-phone stores, the HTTP cache and the daily notification check. */
public class ReelGoodApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        UserPreferences.init(this);
        LibraryRepository.init(this);
        RetrofitClient.init(this);
        Notifications.createChannels(this);
        UpdatesWorker.schedule(this);
    }
}
