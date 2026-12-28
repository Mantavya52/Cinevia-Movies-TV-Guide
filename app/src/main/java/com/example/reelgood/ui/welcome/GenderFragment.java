package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;

/** Welcome screen 2: gender. */
public class GenderFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.GENDER;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_genders;
    }

    @Override
    protected int getItemLayout() {
        return R.layout.item_welcome_row;
    }

    @Override
    protected int getColumns() {
        return 1;
    }

    @Nullable
    @Override
    protected CharSequence getInfo() {
        return getString(R.string.welcome_not_saved);
    }
}
