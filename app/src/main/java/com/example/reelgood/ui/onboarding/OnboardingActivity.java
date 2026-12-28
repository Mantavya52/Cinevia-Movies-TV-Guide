package com.example.reelgood.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.PageIndicatorView;
import com.example.reelgood.ui.common.ViewAnimations;
import com.example.reelgood.ui.country.SelectCountryActivity;
import com.example.reelgood.ui.main.MainActivity;

/**
 * First screen of the app: 4 intro pages (one Fragment each) in a vertical ViewPager2.
 * Users move with the "Next" button or by swiping up/down. The last page swaps "Next" for
 * "Let's Go" (-> Select Country) and "Login". Once onboarding is done it opens home directly.
 */
public class OnboardingActivity extends BaseActivity {

    private ViewPager2 pager;
    private OnboardingPagerAdapter adapter;
    private PageIndicatorView dots;
    private View nextButton;
    private View letsGoButton;
    private View loginButton;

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
        nextButton = findViewById(R.id.intro_btn_next);
        letsGoButton = findViewById(R.id.intro_btn_lets_go);
        loginButton = findViewById(R.id.intro_btn_login);

        setUpPager();
        setUpButtons();
        setUpBackNavigation();
    }

    private void setUpPager() {
        adapter = new OnboardingPagerAdapter(this);
        pager.setAdapter(adapter);
        pager.setPageTransformer(new IntroPageTransformer());
        dots.setDotCount(adapter.getItemCount());

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                dots.onPageScrolled(position, positionOffset);
            }

            @Override
            public void onPageSelected(int position) {
                showLastPageButtons(adapter.isLastPage(position));
            }
        });
    }

    private void setUpButtons() {
        nextButton.setOnClickListener(v -> pager.setCurrentItem(pager.getCurrentItem() + 1, true));
        letsGoButton.setOnClickListener(v -> startActivity(new Intent(this, SelectCountryActivity.class)));
        // Login has no screen yet (agreed for the UI phase); the link is shown but does nothing.
        loginButton.setOnClickListener(v -> { });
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

    /** Cross-fades between "Next" and "Let's Go + Login". */
    private void showLastPageButtons(boolean lastPage) {
        if (lastPage) {
            ViewAnimations.crossFade(letsGoButton, nextButton);
            ViewAnimations.fadeIn(loginButton);
        } else {
            ViewAnimations.crossFade(nextButton, letsGoButton);
            ViewAnimations.fadeOut(loginButton);
        }
    }
}
