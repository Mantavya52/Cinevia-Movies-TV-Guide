package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 6: genres, at least 2. */
public class GenresFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.GENRES;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_genres;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_fire,
                R.drawable.ic_welcome_smile,
                R.drawable.ic_welcome_mask,
                R.drawable.ic_welcome_bolt,
                R.drawable.ic_welcome_moon,
                R.drawable.ic_welcome_rocket,
                R.drawable.ic_welcome_sparkle,
                R.drawable.ic_welcome_heart,
                R.drawable.ic_welcome_gavel,
                R.drawable.ic_welcome_question,
                R.drawable.ic_welcome_mountain,
                R.drawable.ic_welcome_play,
                R.drawable.ic_welcome_book,
                R.drawable.ic_welcome_family,
        };
    }

    @Override
    protected int getItemLayout() {
        return R.layout.item_welcome_genre;
    }

    @Override
    protected int getColumns() {
        return 2;
    }
}
