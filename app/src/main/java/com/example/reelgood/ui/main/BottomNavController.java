package com.example.reelgood.ui.main;

import android.view.View;

import androidx.annotation.NonNull;

import com.example.reelgood.R;

import java.util.EnumMap;
import java.util.Map;

/**
 * Wires the three tab views of {@code layout_bottom_nav}. The selected tab is marked with the
 * view's "selected" state, which turns its icon and label magenta (see nav_item_color).
 */
public final class BottomNavController {

    public interface OnTabSelectedListener {
        void onTabSelected(@NonNull MainTab tab);
    }

    private final Map<MainTab, View> tabViews = new EnumMap<>(MainTab.class);

    public BottomNavController(@NonNull View navBar, @NonNull OnTabSelectedListener listener) {
        tabViews.put(MainTab.DISCOVER, navBar.findViewById(R.id.nav_discover));
        tabViews.put(MainTab.WATCH_NEXT, navBar.findViewById(R.id.nav_watch_next));
        tabViews.put(MainTab.SETTINGS, navBar.findViewById(R.id.nav_settings));
        for (Map.Entry<MainTab, View> entry : tabViews.entrySet()) {
            MainTab tab = entry.getKey();
            entry.getValue().setOnClickListener(v -> listener.onTabSelected(tab));
        }
    }

    public void select(@NonNull MainTab selected) {
        for (Map.Entry<MainTab, View> entry : tabViews.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == selected);
        }
    }
}
