package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Intro page 3 – "Keep track of your shows & movies." */
public class IntroTrackFragment extends BaseFanFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.INTRO_TRACK;
    }

    @Override
    protected int getCardIcon() {
        return R.drawable.ic_welcome_heart;
    }

    @Override
    protected int getPoints() {
        return R.array.intro_track_points;
    }

    @NonNull
    @Override
    protected int[] getPointIcons() {
        return new int[]{
                R.drawable.ic_welcome_tv,
                R.drawable.ic_welcome_calendar,
                R.drawable.ic_welcome_play,
        };
    }
}
