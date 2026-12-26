package com.example.reelgood.ui.onboarding;

import com.example.reelgood.R;

/** Intro page 3 – "Keep track of your shows & movies." */
public class IntroTrackFragment extends BaseIntroFragment {

    public static IntroTrackFragment newInstance() {
        return new IntroTrackFragment();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_intro_track;
    }
}
