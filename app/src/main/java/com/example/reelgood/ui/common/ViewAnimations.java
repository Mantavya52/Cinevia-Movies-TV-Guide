package com.example.reelgood.ui.common;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

/** Small, reusable view animations so every screen moves the same way. */
public final class ViewAnimations {

    public static final long DURATION_SHORT = 200L;
    public static final long DURATION_MEDIUM = 350L;

    private ViewAnimations() {
    }

    /** Fades {@code show} in and {@code hide} out in place. */
    public static void crossFade(@NonNull View show, @NonNull View hide) {
        fadeIn(show);
        fadeOut(hide);
    }

    public static void fadeIn(@NonNull View view) {
        if (view.getVisibility() == View.VISIBLE && view.getAlpha() == 1f) {
            return;
        }
        view.animate().cancel();
        view.setVisibility(View.VISIBLE);
        view.animate()
                .alpha(1f)
                .setDuration(DURATION_SHORT)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }

    public static void fadeOut(@NonNull View view) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }
        view.animate().cancel();
        view.animate()
                .alpha(0f)
                .setDuration(DURATION_SHORT)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> view.setVisibility(View.INVISIBLE))
                .start();
    }

    /** Slides a bottom button up into view (used by the "Done" buttons). */
    public static void slideUpIn(@NonNull View view) {
        if (view.getVisibility() == View.VISIBLE) {
            return;
        }
        view.animate().cancel();
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0f);
        view.setTranslationY(view.getResources().getDisplayMetrics().density * 48f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(DURATION_MEDIUM)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }

    /** Reverse of {@link #slideUpIn(View)}. */
    public static void slideDownOut(@NonNull View view) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }
        view.animate().cancel();
        view.animate()
                .alpha(0f)
                .translationY(view.getResources().getDisplayMetrics().density * 48f)
                .setDuration(DURATION_SHORT)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> view.setVisibility(View.GONE))
                .start();
    }
}
