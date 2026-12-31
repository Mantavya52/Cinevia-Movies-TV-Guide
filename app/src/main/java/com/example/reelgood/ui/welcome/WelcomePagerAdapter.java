package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.List;

/** One Fragment per {@link WelcomeStep} in the given list. */
public class WelcomePagerAdapter extends FragmentStateAdapter {

    private final List<WelcomeStep> steps;

    public WelcomePagerAdapter(@NonNull FragmentActivity activity,
                               @NonNull List<WelcomeStep> steps) {
        super(activity);
        this.steps = steps;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return steps.get(position).createFragment();
    }

    @Override
    public int getItemCount() {
        return steps.size();
    }
}
