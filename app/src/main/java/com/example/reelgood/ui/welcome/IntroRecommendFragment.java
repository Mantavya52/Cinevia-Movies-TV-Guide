package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Intro page 4 – "Recommendations, ratings & more!": what makes the user press play. */
public class IntroRecommendFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.INTRO_RECOMMEND;
    }

    @Override
    protected int getTitles() {
        return R.array.intro_reasons;
    }

    @Override
    protected int getItemLayout() {
        return R.layout.item_welcome_row;
    }

    @Override
    protected int getColumns() {
        return 1;
    }
}
