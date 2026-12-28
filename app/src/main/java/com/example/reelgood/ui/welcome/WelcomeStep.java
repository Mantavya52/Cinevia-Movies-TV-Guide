package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.reelgood.R;

import java.util.function.Supplier;

/** The 13 welcome screens in order, with their texts and how many picks each one needs. */
public enum WelcomeStep {
    LANGUAGE(R.string.welcome_language_title, R.string.welcome_language_body, 1, true, LanguageFragment::new),
    GENDER(R.string.welcome_gender_title, R.string.welcome_gender_body, 1, false, GenderFragment::new),
    BIRTH_DATE(R.string.welcome_birth_title, R.string.welcome_birth_body, 0, false, BirthDateFragment::new),
    AGE_RANGE(R.string.welcome_age_title, R.string.welcome_age_body, 1, false, AgeRangeFragment::new),
    WATCH_TYPE(R.string.welcome_type_title, R.string.welcome_type_body, 1, false, WatchTypeFragment::new),
    GENRES(R.string.welcome_genres_title, R.string.welcome_genres_body, 2, true, GenresFragment::new),
    DEVICES(R.string.welcome_where_title, R.string.welcome_where_body, 1, true, DevicesFragment::new),
    FIND(R.string.welcome_find_title, R.string.welcome_find_body, 1, false, FindTitlesFragment::new),
    WATCH_TIME(R.string.welcome_when_title, R.string.welcome_when_body, 1, false, WatchTimeFragment::new),
    COMPANY(R.string.welcome_with_title, R.string.welcome_with_body, 1, true, CompanyFragment::new),
    DISCOVER(R.string.welcome_discover_title, R.string.welcome_discover_body, 0, false, DiscoverMoviesFragment::new),
    SWIPE(R.string.welcome_swipe_title, R.string.welcome_swipe_body, 0, false, SwipeMoviesFragment::new),
    READY(R.string.welcome_ready_title, R.string.welcome_ready_body, 0, false, GetStartedFragment::new);

    @StringRes
    final int title;
    @StringRes
    final int body;
    /** Picks needed before "Continue" works; 0 when the page has nothing to choose. */
    final int minPicks;
    final boolean multiChoice;
    private final Supplier<Fragment> factory;

    WelcomeStep(@StringRes int title, @StringRes int body, int minPicks, boolean multiChoice,
                @NonNull Supplier<Fragment> factory) {
        this.title = title;
        this.body = body;
        this.minPicks = minPicks;
        this.multiChoice = multiChoice;
        this.factory = factory;
    }

    @NonNull
    Fragment createFragment() {
        return factory.get();
    }
}
