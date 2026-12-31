package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Intro page 2 – "Know where to watch everything.": favourite way to watch. */
public class IntroSearchFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.INTRO_SEARCH;
    }

    @Override
    protected int getTitles() {
        return R.array.intro_ways;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_tv,
                R.drawable.ic_welcome_sparkle,
                R.drawable.ic_welcome_play,
                R.drawable.ic_welcome_heart,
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
