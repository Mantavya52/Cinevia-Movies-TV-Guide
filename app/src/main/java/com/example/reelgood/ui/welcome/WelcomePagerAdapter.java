package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/** One Fragment per {@link WelcomeStep}. */
class WelcomePagerAdapter extends FragmentStateAdapter {

    WelcomePagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return WelcomeStep.values()[position].createFragment();
    }

    @Override
    public int getItemCount() {
        return WelcomeStep.values().length;
    }
}
