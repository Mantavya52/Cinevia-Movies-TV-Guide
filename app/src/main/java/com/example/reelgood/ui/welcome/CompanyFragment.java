package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 10: who the user watches with. */
public class CompanyFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.COMPANY;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_company;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_person,
                R.drawable.ic_welcome_heart,
                R.drawable.ic_welcome_family,
                R.drawable.ic_welcome_friends,
        };
    }

    @Override
    protected int getItemLayout() {
        return R.layout.item_welcome_card;
    }

    @Override
    protected int getColumns() {
        return 2;
    }
}
