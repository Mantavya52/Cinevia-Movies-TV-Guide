package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 2: kinds of movies the user loves. */
public class MovieKindFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.KINDS;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_kinds;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_bolt,
                R.drawable.ic_welcome_book,
                R.drawable.ic_welcome_rocket,
                R.drawable.ic_welcome_heart,
                R.drawable.ic_welcome_gavel,
                R.drawable.ic_welcome_sparkle,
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
