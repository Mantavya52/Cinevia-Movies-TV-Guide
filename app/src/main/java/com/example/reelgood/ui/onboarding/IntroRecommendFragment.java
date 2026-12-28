package com.example.reelgood.ui.onboarding;

import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.remote.TmdbImages;

/** Intro page 4 – "Recommendations, ratings & more!" (last page, shows Let's Go). */
public class IntroRecommendFragment extends BaseIntroFragment {

    /** Infinity War (the rating below is its TMDB score) and Endgame. */
    private static final String POSTER_MAIN = "/7WsyChQLEftFiDOVTGkv3hFpyyt.jpg";
    private static final String POSTER_SIDE = "/jtDv3lCnST0fZRvdYFwR5CVwK2x.jpg";

    private static final long THUMB_DURATION = 500L;

    private View thumb;

    public static IntroRecommendFragment newInstance() {
        return new IntroRecommendFragment();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_intro_recommend;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadArt(view.findViewById(R.id.art_poster_main), TmdbImages.poster(POSTER_MAIN,
                getResources().getDimensionPixelSize(R.dimen.art_recommend_poster_main_width)));
        // Asks for the slot's height as width: the slot is narrow, so the picture is cropped.
        loadArt(view.findViewById(R.id.art_poster_side), TmdbImages.poster(POSTER_SIDE,
                getResources().getDimensionPixelSize(R.dimen.art_recommend_poster_side_height)));

        // Hidden before the page slides in, so it never shows, vanishes and shows again.
        thumb = view.findViewById(R.id.art_thumb);
        thumb.setScaleX(0f);
        thumb.setScaleY(0f);
    }

    /** The neon thumbs-up "pops" in once the page is shown, and then stays. */
    @Override
    public void onResume() {
        super.onResume();
        thumb.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(THUMB_DURATION)
                .setInterpolator(new OvershootInterpolator(2f))
                .start();
    }
}
