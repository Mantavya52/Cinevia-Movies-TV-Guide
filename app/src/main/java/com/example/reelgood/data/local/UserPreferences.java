package com.example.reelgood.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Everything the user picks that is kept on the phone: onboarding choices, the local account
 * (name, email) and the Settings switches. There is no server account.
 * Call {@link #init(Context)} once from Application.onCreate.
 */
public final class UserPreferences {

    private static final String FILE = "reelgood_prefs";
    private static final String KEY_ONBOARDED = "onboarded";
    private static final String KEY_COUNTRY = "country";
    private static final String KEY_SERVICES = "services";
    private static final String KEY_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PUSH_TO_SEE = "push_to_see";
    private static final String KEY_PUSH_EPISODES = "push_new_episode";
    /** New key: "watch_next_home" could be switched on by mistake, so its old value is ignored. */
    private static final String KEY_WATCH_NEXT_HOME = "watch_next_is_home";
    private static final String KEY_SHOW_LIBRARY_IN_BROWSE = "show_library_in_browse";
    private static final String KEY_ONLY_ON_SERVICES = "only_episodes_on_services";
    private static final String KEY_ASKED_NOTIFICATIONS = "asked_notifications";

    public static final String DEFAULT_COUNTRY = "US";

    @Nullable
    private static UserPreferences instance;

    private final SharedPreferences prefs;
    /** Bumped whenever the country or the picked services change. */
    private final MutableLiveData<Integer> selectionVersion = new MutableLiveData<>(0);

    private UserPreferences(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static synchronized void init(@NonNull Context context) {
        if (instance == null) {
            instance = new UserPreferences(context);
        }
    }

    @NonNull
    public static UserPreferences getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserPreferences.init() was not called");
        }
        return instance;
    }

    // region Onboarding picks

    public boolean isOnboarded() {
        return prefs.getBoolean(KEY_ONBOARDED, false);
    }

    public void setOnboarded(boolean onboarded) {
        prefs.edit().putBoolean(KEY_ONBOARDED, onboarded).apply();
    }

    @NonNull
    public String getCountryCode() {
        String code = prefs.getString(KEY_COUNTRY, DEFAULT_COUNTRY);
        return code != null ? code : DEFAULT_COUNTRY;
    }

    public void setCountryCode(@NonNull String code) {
        prefs.edit().putString(KEY_COUNTRY, code).apply();
        bumpSelection();
    }

    /** Ids of the picked services (StreamingService.getId()). */
    @NonNull
    public Set<String> getServiceIds() {
        Set<String> ids = prefs.getStringSet(KEY_SERVICES, null);
        return ids != null ? Collections.unmodifiableSet(new HashSet<>(ids))
                : Collections.emptySet();
    }

    public void setServiceIds(@NonNull Set<String> ids) {
        prefs.edit().putStringSet(KEY_SERVICES, new HashSet<>(ids)).apply();
        bumpSelection();
    }

    /** Changes whenever the country or services change; screens reload when they see it. */
    @NonNull
    public LiveData<Integer> getSelectionVersion() {
        return selectionVersion;
    }

    private void bumpSelection() {
        Integer current = selectionVersion.getValue();
        selectionVersion.setValue(current == null ? 1 : current + 1);
    }

    // endregion

    // region Local account

    @NonNull
    public String getFullName() {
        return prefs.getString(KEY_NAME, "");
    }

    public void setFullName(@NonNull String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    @NonNull
    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public void setEmail(@NonNull String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    // endregion

    // region Notifications (push only)

    public boolean isPushToSee() {
        return prefs.getBoolean(KEY_PUSH_TO_SEE, true);
    }

    public void setPushToSee(boolean push) {
        prefs.edit().putBoolean(KEY_PUSH_TO_SEE, push).apply();
    }

    public boolean isPushNewEpisode() {
        return prefs.getBoolean(KEY_PUSH_EPISODES, true);
    }

    public void setPushNewEpisode(boolean push) {
        prefs.edit().putBoolean(KEY_PUSH_EPISODES, push).apply();
    }

    public boolean wasNotificationPermissionAsked() {
        return prefs.getBoolean(KEY_ASKED_NOTIFICATIONS, false);
    }

    public void setNotificationPermissionAsked() {
        prefs.edit().putBoolean(KEY_ASKED_NOTIFICATIONS, true).apply();
    }

    // endregion

    // region Browse settings

    public boolean isWatchNextHome() {
        return prefs.getBoolean(KEY_WATCH_NEXT_HOME, false);
    }

    public void setWatchNextHome(boolean on) {
        prefs.edit().putBoolean(KEY_WATCH_NEXT_HOME, on).apply();
    }

    /** Off by default: seen, To See and tracked titles are hidden from browse lists. */
    public boolean isShowLibraryInBrowse() {
        return prefs.getBoolean(KEY_SHOW_LIBRARY_IN_BROWSE, false);
    }

    public void setShowLibraryInBrowse(boolean on) {
        prefs.edit().putBoolean(KEY_SHOW_LIBRARY_IN_BROWSE, on).apply();
    }

    /** On by default: Watch Next lists only episodes available on the user's services. */
    public boolean isOnlyEpisodesOnServices() {
        return prefs.getBoolean(KEY_ONLY_ON_SERVICES, true);
    }

    public void setOnlyEpisodesOnServices(boolean on) {
        prefs.edit().putBoolean(KEY_ONLY_ON_SERVICES, on).apply();
    }

    // endregion
}
