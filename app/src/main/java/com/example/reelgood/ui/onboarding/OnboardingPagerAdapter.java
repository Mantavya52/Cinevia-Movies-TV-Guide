package com.example.reelgood.ui.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/** Supplies the 4 intro Fragments to the onboarding ViewPager2, in order. */
public class OnboardingPagerAdapter extends FragmentStateAdapter {

    public static final int PAGE_COUNT = 4;

    public OnboardingPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return IntroServicesFragment.newInstance();
            case 1:
                return IntroSearchFragment.newInstance();
            case 2:
                return IntroTrackFragment.newInstance();
            case 3:
                return IntroRecommendFragment.newInstance();
            default:
                throw new IllegalArgumentException("Unknown intro page: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return PAGE_COUNT;
    }

    public boolean isLastPage(int position) {
        return position == PAGE_COUNT - 1;
    }
}
