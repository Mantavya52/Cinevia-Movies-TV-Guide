package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 8: how long a movie should be. */
public class MovieLengthFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.LENGTH;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_lengths;
    }

    @Override
    protected int getSubtitles() {
        return R.array.welcome_lengths_about;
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
