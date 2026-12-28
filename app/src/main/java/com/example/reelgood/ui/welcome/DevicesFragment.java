package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

/** Welcome screen 7: screens the user watches on. */
public class DevicesFragment extends BaseChoiceFragment {

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.DEVICES;
    }

    @Override
    protected int getTitles() {
        return R.array.welcome_devices;
    }

    @NonNull
    @Override
    protected int[] getIcons() {
        return new int[]{
                R.drawable.ic_welcome_phone,
                R.drawable.ic_welcome_tv,
                R.drawable.ic_welcome_tablet,
                R.drawable.ic_welcome_laptop,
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
