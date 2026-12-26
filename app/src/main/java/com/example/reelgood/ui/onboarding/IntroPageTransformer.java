package com.example.reelgood.ui.onboarding;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.viewpager2.widget.ViewPager2;

import com.example.reelgood.R;

/**
 * Vertical page transition: the leaving page fades out while its artwork moves a little slower
 * than the text (parallax), which gives the swipe some depth.
 */
public class IntroPageTransformer implements ViewPager2.PageTransformer {

    private static final float ART_PARALLAX = 0.3f;

    @Override
    public void transformPage(@NonNull View page, float position) {
        float absPosition = Math.abs(position);
        if (absPosition >= 1f) {
            page.setAlpha(0f);
            return;
        }
        page.setAlpha(1f - absPosition);

        View artArea = page.findViewById(R.id.intro_art_area);
        if (artArea != null) {
            artArea.setTranslationY(-position * page.getHeight() * ART_PARALLAX);
        }
    }
}
