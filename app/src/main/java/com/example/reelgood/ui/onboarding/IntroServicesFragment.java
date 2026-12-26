package com.example.reelgood.ui.onboarding;

import com.example.reelgood.R;

/** Intro page 1 – "One app. Every service." */
public class IntroServicesFragment extends BaseIntroFragment {

    public static IntroServicesFragment newInstance() {
        return new IntroServicesFragment();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_intro_services;
    }
}
