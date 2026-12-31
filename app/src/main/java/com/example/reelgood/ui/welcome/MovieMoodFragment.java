package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 4: what a good movie should do to you. */
public class MovieMoodFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.MOOD;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_moods;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_smile,
                R.drawable.ic_welcome_moon,
                R.drawable.ic_welcome_heart,
                R.drawable.ic_welcome_rocket,
        };
    }

    @Override
    protected int getItemLayout() {
        return R.layout.item_welcome_card;
    }

    @Override
    protected int getColumns() {
        return 2;
    }
}
