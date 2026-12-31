package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 3: favourite movie era. */
public class MovieEraFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.ERA;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_eras;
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
