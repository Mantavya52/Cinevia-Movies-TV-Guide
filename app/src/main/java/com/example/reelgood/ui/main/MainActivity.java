package com.example.reelgood.ui.main;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.NavHost;
import com.example.reelgood.ui.discover.DiscoverFragment;
import com.example.reelgood.ui.settings.SettingsFragment;
import com.example.reelgood.ui.watchnext.WatchNextFragment;

/**
 * Home screen after onboarding: hosts the Discover / Watch Next / Settings tabs.
 * Tabs are kept alive (shown/hidden), so each keeps its scroll position when you come back.
 * Opens on Discover, or on Watch Next when that is set as home; Back from another tab
 * returns to the home tab first.
 */
public class MainActivity extends BaseActivity implements NavHost {

    private static final String STATE_TAB = "selected_tab";
    private static final String EXTRA_TAB = "tab";

    private BottomNavController bottomNav;
    private MainTab homeTab = MainTab.DISCOVER;
    @Nullable
    private MainTab currentTab;

    private final OnBackPressedCallback backToHome = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
            showTab(homeTab);
        }
    };

    /** Brings the home screen to the front on {@code tab}, closing screens above it. */
    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull MainTab tab) {
        return new Intent(context, MainActivity.class)
                .putExtra(EXTRA_TAB, tab.name())
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applySystemBarPadding(findViewById(R.id.main_root));

        homeTab = UserPreferences.getInstance().isWatchNextHome()
                ? MainTab.WATCH_NEXT : MainTab.DISCOVER;
        bottomNav = new BottomNavController(findViewById(R.id.main_bottom_nav), this::showTab);
        getOnBackPressedDispatcher().addCallback(this, backToHome);

        MainTab start = parseTab(savedInstanceState != null
                ? savedInstanceState.getString(STATE_TAB) : null);
        if (start == null) {
            start = parseTab(getIntent().getStringExtra(EXTRA_TAB));
        }
        showTab(start != null ? start : homeTab);
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        MainTab tab = parseTab(intent.getStringExtra(EXTRA_TAB));
        if (tab != null) {
            showTab(tab);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (currentTab != null) {
            outState.putString(STATE_TAB, currentTab.name());
        }
    }

    @NonNull
    @Override
    public MainTab getNavTab() {
        return currentTab != null ? currentTab : homeTab;
    }

    private void showTab(@NonNull MainTab tab) {
        FragmentManager fragments = getSupportFragmentManager();
        if (tab == currentTab && fragments.findFragmentByTag(tab.name()) != null) {
            return;
        }
        currentTab = tab;
        bottomNav.select(tab);
        backToHome.setEnabled(tab != homeTab);

        FragmentTransaction transaction = fragments.beginTransaction().setReorderingAllowed(true);
        for (MainTab each : MainTab.values()) {
            Fragment fragment = fragments.findFragmentByTag(each.name());
            if (each == tab) {
                if (fragment == null) {
                    transaction.add(R.id.main_container, createFragment(each), each.name());
                } else {
                    transaction.show(fragment);
                }
            } else if (fragment != null) {
                transaction.hide(fragment);
            }
        }
        transaction.commit();
    }

    @NonNull
    private static Fragment createFragment(@NonNull MainTab tab) {
        switch (tab) {
            case WATCH_NEXT:
                return new WatchNextFragment();
            case SETTINGS:
                return new SettingsFragment();
            case DISCOVER:
            default:
                return new DiscoverFragment();
        }
    }

    @Nullable
    private static MainTab parseTab(@Nullable String name) {
        if (name == null) {
            return null;
        }
        try {
            return MainTab.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
