package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 1: languages, as chips. */
public class LanguageFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.LANGUAGE;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_languages;
    }

    @Override
    protected int getSubtitles() {
        return R.array.welcome_languages_native;
    }

    @Override
    protected int getItemLayout() {
        return R.layout.item_welcome_chip;
    }

    @Override
    protected int getColumns() {
        return FLOW;
    }
}
