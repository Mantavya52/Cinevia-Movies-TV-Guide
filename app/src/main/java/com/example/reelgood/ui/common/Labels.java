package com.example.reelgood.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.reelgood.R;

import java.util.HashMap;
import java.util.Map;

/**
 * Translates the fixed English names that come from TMDB or the app's own lists: genres,
 * collections, countries, jobs. Names it doesn't know (titles, people) are returned unchanged.
 */
public final class Labels {

    private static final String JOB_SEPARATOR = ", ";
    private static final String KNOWN_FOR_SEPARATOR = " · ";
    private static final Map<String, Integer> NAMES = new HashMap<>();

    static {
        NAMES.put("Action", R.string.genre_action);
        NAMES.put("Adventure", R.string.genre_adventure);
        NAMES.put("Action & Adventure", R.string.genre_action_adventure);
        NAMES.put("Animation", R.string.genre_animation);
        NAMES.put("Comedy", R.string.genre_comedy);
        NAMES.put("Crime", R.string.genre_crime);
        NAMES.put("Documentary", R.string.genre_documentary);
        NAMES.put("Drama", R.string.genre_drama);
        NAMES.put("Family", R.string.genre_family);
        NAMES.put("Fantasy", R.string.genre_fantasy);
        NAMES.put("History", R.string.genre_history);
        NAMES.put("Horror", R.string.genre_horror);
        NAMES.put("Kids", R.string.genre_kids);
        NAMES.put("Music", R.string.genre_music);
        NAMES.put("Mystery", R.string.genre_mystery);
        NAMES.put("News", R.string.genre_news);
        NAMES.put("Reality", R.string.genre_reality);
        NAMES.put("Romance", R.string.genre_romance);
        NAMES.put("Science Fiction", R.string.genre_science_fiction);
        NAMES.put("Sci-Fi & Fantasy", R.string.genre_sci_fi_fantasy);
        NAMES.put("Soap", R.string.genre_soap);
        NAMES.put("Talk", R.string.genre_talk);
        NAMES.put("Thriller", R.string.genre_thriller);
        NAMES.put("TV Movie", R.string.genre_tv_movie);
        NAMES.put("War", R.string.genre_war);
        NAMES.put("War & Politics", R.string.genre_war_politics);
        NAMES.put("Western", R.string.genre_western);

        NAMES.put("Best Sci-Fi", R.string.collection_sci_fi);
        NAMES.put("Female Directors", R.string.collection_female_directors);
        NAMES.put("1980s Movies", R.string.collection_1980s);
        NAMES.put("Award Winners", R.string.collection_award_winners);

        NAMES.put("United States of America", R.string.country_us);
        NAMES.put("Australia", R.string.country_au);
        NAMES.put("Canada", R.string.country_ca);
        NAMES.put("New Zealand", R.string.country_nz);
        NAMES.put("United Kingdom", R.string.country_gb);

        NAMES.put("Acting", R.string.job_acting);
        NAMES.put("Directing", R.string.job_directing);
        NAMES.put("Writing", R.string.job_writing);
        NAMES.put("Production", R.string.job_production);
        NAMES.put("Sound", R.string.job_sound);
        NAMES.put("Camera", R.string.job_camera);
        NAMES.put("Editing", R.string.job_editing);
        NAMES.put("Art", R.string.job_art);
        NAMES.put("Crew", R.string.job_crew);
        NAMES.put("Director", R.string.job_director);
        NAMES.put("Writer", R.string.job_writer);
        NAMES.put("Screenplay", R.string.job_screenplay);
        NAMES.put("Creator", R.string.job_creator);
    }

    private Labels() {
    }

    @NonNull
    public static String of(@NonNull Context context, @NonNull String name) {
        @StringRes Integer label = NAMES.get(name);
        return label == null ? name : context.getString(label);
    }

    /** A person's second line: "Director, Writer", "Acting · The Matrix" or a character. */
    @Nullable
    public static String ofPerson(@NonNull Context context, @Nullable String line) {
        if (line == null) {
            return null;
        }
        int knownFor = line.indexOf(KNOWN_FOR_SEPARATOR);
        if (knownFor > 0) {
            return of(context, line.substring(0, knownFor)) + line.substring(knownFor);
        }
        String[] jobs = line.split(JOB_SEPARATOR);
        for (int i = 0; i < jobs.length; i++) {
            if (!NAMES.containsKey(jobs[i])) {
                return line;
            }
            jobs[i] = of(context, jobs[i]);
        }
        return String.join(JOB_SEPARATOR, jobs);
    }
}
