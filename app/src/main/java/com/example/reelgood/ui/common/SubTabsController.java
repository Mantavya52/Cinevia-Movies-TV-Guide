package com.example.reelgood.ui.common;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.reelgood.R;

/**
 * Small text tabs with a magenta underline under the selected one ({@code layout_sub_tabs}):
 * "Continue Watching / Coming Soon", "To See / Seen It".
 */
public final class SubTabsController {

    private final TextView[] labels = new TextView[2];
    private final View[] lines = new View[2];
    private int selected = -1;

    public SubTabsController(@NonNull View root, @StringRes int first, @StringRes int second,
                             @NonNull TabBarController.Listener listener) {
        labels[0] = root.findViewById(R.id.sub_tab_first);
        labels[1] = root.findViewById(R.id.sub_tab_second);
        lines[0] = root.findViewById(R.id.sub_tab_first_line);
        lines[1] = root.findViewById(R.id.sub_tab_second_line);
        labels[0].setText(first);
        labels[1].setText(second);
        for (int i = 0; i < labels.length; i++) {
            int index = i;
            labels[i].setOnClickListener(v -> {
                if (index != selected) {
                    select(index);
                    listener.onTabSelected(index);
                }
            });
        }
    }

    public void select(int index) {
        selected = index;
        for (int i = 0; i < labels.length; i++) {
            labels[i].setSelected(i == index);
            lines[i].setVisibility(i == index ? View.VISIBLE : View.INVISIBLE);
        }
    }

    public int getSelected() {
        return selected;
    }
}
