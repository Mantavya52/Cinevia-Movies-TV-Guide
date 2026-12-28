package com.example.reelgood.ui.onboarding;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.remote.TmdbImages;

/** Intro page 2 – "Know where to watch everything." */
public class IntroSearchFragment extends BaseIntroFragment {

    /** "The Avengers", the title in the search chip. */
    private static final String POSTER = "/RYMX2wcKCBAr24UyPD7xwmjaTn.jpg";

    public static IntroSearchFragment newInstance() {
        return new IntroSearchFragment();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_intro_search;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadArt(view.findViewById(R.id.art_poster), TmdbImages.poster(POSTER,
                getResources().getDimensionPixelSize(R.dimen.art_search_poster_width)));
    }
}
