package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 1: the language of the app, as chips. Settings opens it too. */
public class LanguageFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.LANGUAGE;
    }

    @Override
    protected int getTitles() {
        return R.array.language_names;
    }

    @Override
    protected int getSubtitles() {
        return R.array.language_natives;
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
