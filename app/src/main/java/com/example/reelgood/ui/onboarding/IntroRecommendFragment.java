package com.example.reelgood.ui.onboarding;

import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Intro page 4 – "Recommendations, ratings & more!" (last page, shows Let's Go + Login). */
public class IntroRecommendFragment extends BaseIntroFragment {

    private static final long THUMB_DELAY = 350L;
    private static final long THUMB_DURATION = 500L;

    public static IntroRecommendFragment newInstance() {
        return new IntroRecommendFragment();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_intro_recommend;
    }

    /** The neon thumbs-up "pops" in after the posters. */
    @Override
    protected void onEntranceAnimation(@NonNull View art) {
        View thumb = art.findViewById(R.id.art_thumb);
        thumb.animate().cancel();
        thumb.setScaleX(0f);
        thumb.setScaleY(0f);
        thumb.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(THUMB_DELAY)
                .setDuration(THUMB_DURATION)
                .setInterpolator(new OvershootInterpolator(2f))
                .start();
    }
}
