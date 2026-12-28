package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 5: movies, TV shows or both. */
public class WatchTypeFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.WATCH_TYPE;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_types;
    }

    @Override
    protected int getSubtitles() {
        return R.array.welcome_types_about;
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
