package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 9: usual watching time. */
public class WatchTimeFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.WATCH_TIME;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_times;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_coffee,
                R.drawable.ic_welcome_sun,
                R.drawable.ic_welcome_moon,
                R.drawable.ic_welcome_calendar,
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
