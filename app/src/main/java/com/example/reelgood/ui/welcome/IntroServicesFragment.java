package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Intro page 1 – "One app. Every service." */
public class IntroServicesFragment extends BaseFanFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.INTRO_SERVICES;
    }

    @Override
    protected int getCardIcon() {
        return R.drawable.ic_welcome_tv;
    }

    @Override
    protected int getPoints() {
        return R.array.intro_services_points;
    }

    @NonNull
    @Override
    protected int[] getPointIcons() {
        return new int[]{
                R.drawable.ic_welcome_sparkle,
                R.drawable.ic_welcome_phone,
                R.drawable.ic_welcome_play,
        };
    }
}
