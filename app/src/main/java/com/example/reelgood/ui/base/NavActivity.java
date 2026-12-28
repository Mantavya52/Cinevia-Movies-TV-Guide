package com.example.reelgood.ui.base;

import android.view.View;

import androidx.annotation.NonNull;

import com.example.reelgood.ui.common.NavHost;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.main.BottomNavController;
import com.example.reelgood.ui.main.MainTab;

/**
 * A screen opened from a tab that still shows the bottom navigation bar (browse lists,
 * Roulette, Search Party). Its tab stays selected; tapping any tab goes back home to it.
 */
public abstract class NavActivity extends BaseActivity implements NavHost {

    /** Name of the {@link MainTab} the screen was opened from. */
    public static final String EXTRA_NAV_TAB = "nav_tab";

    /** Call once the layout with {@code layout_bottom_nav} is set. */
    protected void setUpBottomNav(@NonNull View navBar) {
        BottomNavController controller =
                new BottomNavController(navBar, tab -> Navigator.tab(this, tab));
        controller.select(getNavTab());
    }

    @NonNull
    @Override
    public MainTab getNavTab() {
        String name = getIntent().getStringExtra(EXTRA_NAV_TAB);
        if (name != null) {
            try {
                return MainTab.valueOf(name);
            } catch (IllegalArgumentException ignored) {
                // Fall through to Discover.
            }
        }
        return MainTab.DISCOVER;
    }
}
