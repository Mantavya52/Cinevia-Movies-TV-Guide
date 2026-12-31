package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 11: what the app helps to discover. */
public class DiscoverMoviesFragment extends BaseFanFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.DISCOVER;
    }

    @Override
    protected int getCardIcon() {
        return R.drawable.ic_play;
    }

    @Override
    protected int getPoints() {
        return R.array.welcome_discover_points;
    }

    @NonNull
    @Override
    protected int[] getPointIcons() {
        return new int[]{
                R.drawable.ic_welcome_fire,
                R.drawable.ic_welcome_tv,
                R.drawable.ic_welcome_heart,
        };
    }
}
