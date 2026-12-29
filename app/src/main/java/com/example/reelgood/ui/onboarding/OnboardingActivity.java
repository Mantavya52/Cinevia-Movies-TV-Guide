package com.example.reelgood.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.PageIndicatorView;
import com.example.reelgood.ui.main.MainActivity;
import com.example.reelgood.ui.welcome.GetStartedActivity;

/**
 * Shown to new users after Select Services: 4 intro pages (one Fragment each) in a vertical ViewPager2.
 * Users move with the button or by swiping up/down. The last page opens Get Started. Once onboarding is done it opens home directly.
 */
public class OnboardingActivity extends BaseActivity {

    private ViewPager2 pager;
    private OnboardingPagerAdapter adapter;
    private PageIndicatorView dots;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (UserPreferences.getInstance().isOnboarded()) {
            // Picks are saved: go straight home.
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_onboarding);
        applySystemBarPadding(findViewById(R.id.onboarding_root));

        pager = findViewById(R.id.intro_pager);
        dots = findViewById(R.id.intro_dots);

        setUpPager();
        setUpButton();
        setUpBackNavigation();
    }

    private void setUpPager() {
        adapter = new OnboardingPagerAdapter(this);
        pager.setAdapter(adapter);
        // All pages are ready up front, so their pictures don't pop in after a slide.
        pager.setOffscreenPageLimit(adapter.getItemCount() - 1);
        pager.setPageTransformer(new IntroPageTransformer());
        dots.setDotCount(adapter.getItemCount());

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                dots.onPageScrolled(position, positionOffset);
            }
        });
    }

    private void setUpButton() {
        findViewById(R.id.intro_button).setOnClickListener(v -> {
            int current = pager.getCurrentItem();
            if (adapter.isLastPage(current)) {
                startActivity(new Intent(this, GetStartedActivity.class));
            } else {
                pager.setCurrentItem(current + 1, true);
            }
        });
    }

    /** Back on pages 2-4 goes to the previous page instead of closing the app. */
    private void setUpBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                int current = pager.getCurrentItem();
                if (current > 0) {
                    pager.setCurrentItem(current - 1, true);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}
