package com.example.reelgood.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.reelgood.R;

/**
 * Shared behaviour for the 4 intro pages.
 * Each page only supplies its layout; this class scales the artwork for the screen size and
 * plays the entrance animation every time the page becomes the current one.
 *
 * Layout contract: every intro layout has views with ids
 * {@code intro_art}, {@code intro_title} and {@code intro_body}.
 */
public abstract class BaseIntroFragment extends Fragment {

    private static final long ART_DURATION = 600L;
    private static final long TEXT_DURATION = 450L;
    private static final long TEXT_DELAY = 120L;
    private static final float ART_START_SCALE = 0.92f;

    private View art;
    private View title;
    private View body;
    private float artScale = 1f;
    private float slideDistance;

    /** The page's layout resource. */
    @LayoutRes
    protected abstract int getLayoutRes();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(getLayoutRes(), container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        art = view.findViewById(R.id.intro_art);
        title = view.findViewById(R.id.intro_title);
        body = view.findViewById(R.id.intro_body);

        // Art is designed at phone size; the fraction resource shrinks/grows it per device class.
        artScale = getResources().getFraction(R.fraction.intro_art_scale, 1, 1);
        slideDistance = getResources().getDimension(R.dimen.space_xl);
        art.setScaleX(artScale);
        art.setScaleY(artScale);
    }

    /** ViewPager2 only resumes the visible page, so this runs whenever the page is shown. */
    @Override
    public void onResume() {
        super.onResume();
        playEntranceAnimation();
    }

    private void playEntranceAnimation() {
        FastOutSlowInInterpolator interpolator = new FastOutSlowInInterpolator();

        art.animate().cancel();
        art.setAlpha(0f);
        art.setTranslationY(slideDistance);
        art.setScaleX(artScale * ART_START_SCALE);
        art.setScaleY(artScale * ART_START_SCALE);
        art.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(artScale)
                .scaleY(artScale)
                .setDuration(ART_DURATION)
                .setInterpolator(interpolator)
                .start();

        animateText(title, 0, interpolator);
        animateText(body, TEXT_DELAY, interpolator);
        onEntranceAnimation(art);
    }

    private void animateText(View view, long delay, FastOutSlowInInterpolator interpolator) {
        view.animate().cancel();
        view.setAlpha(0f);
        view.setTranslationY(slideDistance / 2f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(TEXT_DURATION)
                .setInterpolator(interpolator)
                .start();
    }

    /** Optional hook for page-specific extra motion. */
    protected void onEntranceAnimation(@NonNull View art) {
    }
}
