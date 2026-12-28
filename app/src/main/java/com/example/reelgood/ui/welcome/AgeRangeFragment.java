package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 4: age range. */
public class AgeRangeFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.AGE_RANGE;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_ages;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_sparkle,
                R.drawable.ic_welcome_rocket,
                R.drawable.ic_welcome_bolt,
                R.drawable.ic_welcome_fire,
                R.drawable.ic_welcome_sun,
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
