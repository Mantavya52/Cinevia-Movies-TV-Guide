package com.example.reelgood.ui.onboarding;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.remote.TmdbImages;

/** Intro page 3 – "Keep track of your shows & movies." */
public class IntroTrackFragment extends BaseIntroFragment {

    /** Wide picture of "Rick and Morty", the show named in the artwork. */
    private static final String PICTURE = "/iFOkrSrJRwE27PwbyQeYLlMJXzw.jpg";

    public static IntroTrackFragment newInstance() {
        return new IntroTrackFragment();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_intro_track;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadArt(view.findViewById(R.id.art_poster), TmdbImages.backdrop(PICTURE,
                getResources().getDimensionPixelSize(R.dimen.art_track_poster_width)));
    }
}
