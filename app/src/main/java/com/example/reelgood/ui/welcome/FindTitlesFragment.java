package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 8: how the user finds titles. */
public class FindTitlesFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.FIND;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_finds;
    }

    @Override
    protected int getSubtitles() {
        return R.array.welcome_finds_about;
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
