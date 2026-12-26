package com.example.reelgood.ui.onboarding;

import com.example.reelgood.R;

/** Intro page 2 – "Know where to watch everything." */
public class IntroSearchFragment extends BaseIntroFragment {

    public static IntroSearchFragment newInstance() {
        return new IntroSearchFragment();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_intro_search;
    }
}
