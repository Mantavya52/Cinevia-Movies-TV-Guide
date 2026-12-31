package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.reelgood.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Supplier;

/** The 12 welcome screens and the 4 intro pages in order, with their texts and how many picks each one needs. */
public enum WelcomeStep {
    LANGUAGE(R.string.welcome_language_title, R.string.welcome_language_body, 1, false, LanguageFragment::new),
    KINDS(R.string.welcome_kinds_title, R.string.welcome_kinds_body, 1, true, MovieKindFragment::new),
    ERA(R.string.welcome_era_title, R.string.welcome_era_body, 1, false, MovieEraFragment::new),
    MOOD(R.string.welcome_mood_title, R.string.welcome_mood_body, 1, false, MovieMoodFragment::new),
    WATCH_TYPE(R.string.welcome_type_title, R.string.welcome_type_body, 1, false, WatchTypeFragment::new),
    GENRES(R.string.welcome_genres_title, R.string.welcome_genres_body, 2, true, GenresFragment::new),
    DEVICES(R.string.welcome_where_title, R.string.welcome_where_body, 1, true, DevicesFragment::new),
    LENGTH(R.string.welcome_length_title, R.string.welcome_length_body, 1, false, MovieLengthFragment::new),
    WATCH_TIME(R.string.welcome_when_title, R.string.welcome_when_body, 1, false, WatchTimeFragment::new),
    COMPANY(R.string.welcome_with_title, R.string.welcome_with_body, 1, true, CompanyFragment::new),
    DISCOVER(R.string.welcome_discover_title, R.string.welcome_discover_body, 0, false, DiscoverMoviesFragment::new),
    SWIPE(R.string.welcome_swipe_title, R.string.welcome_swipe_body, 0, false, SwipeMoviesFragment::new),

    INTRO_SERVICES(R.string.intro_services_title, R.string.intro_services_body, 0, false, IntroServicesFragment::new),
    INTRO_SEARCH(R.string.intro_search_title, R.string.intro_search_body, 1, false, IntroSearchFragment::new),
    INTRO_TRACK(R.string.intro_track_title, R.string.intro_track_body, 0, false, IntroTrackFragment::new),
    INTRO_RECOMMEND(R.string.intro_recommend_title, R.string.intro_recommend_body, 1, false, IntroRecommendFragment::new);

    /** Before Select Country. */
    public static final List<WelcomeStep> WELCOME = steps(LANGUAGE, SWIPE);
    /** After Select Services. */
    public static final List<WelcomeStep> INTRO = steps(INTRO_SERVICES, INTRO_RECOMMEND);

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
    private static List<WelcomeStep> steps(@NonNull WelcomeStep first, @NonNull WelcomeStep last) {
        return Collections.unmodifiableList(new ArrayList<>(EnumSet.range(first, last)));
    }

    @NonNull
    Fragment createFragment() {
        return factory.get();
    }
}
