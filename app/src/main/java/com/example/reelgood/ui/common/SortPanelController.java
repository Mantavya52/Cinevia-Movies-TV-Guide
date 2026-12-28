package com.example.reelgood.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.TextViewCompat;

import com.example.reelgood.R;
import com.example.reelgood.data.model.SortOption;

import java.util.EnumMap;
import java.util.Map;

/**
 * "Sort By" panel ({@code layout_sort_panel}). Picking an option checks it and reports it;
 * the screen decides what else to show or hide while the panel is open.
 */
public final class SortPanelController {

    public interface Listener {
        void onSortChosen(@NonNull SortOption option);

        /** The panel was opened or closed. */
        void onSortPanelShown(boolean shown);
    }

    private final View panel;
    private final Listener listener;
    private final Map<SortOption, TextView> rows = new EnumMap<>(SortOption.class);

    public SortPanelController(@NonNull View panel, @NonNull Listener listener) {
        this.panel = panel;
        this.listener = listener;
        ViewGroup options = panel.findViewById(R.id.sort_options);
        LayoutInflater inflater = LayoutInflater.from(panel.getContext());
        for (SortOption option : SortOption.values()) {
            TextView row = (TextView) inflater.inflate(R.layout.item_sort_option, options, false);
            row.setText(option.getLabelRes());
            row.setOnClickListener(v -> {
                select(option);
                listener.onSortChosen(option);
            });
            options.addView(row);
            rows.put(option, row);
        }
        panel.findViewById(R.id.sort_close).setOnClickListener(v -> show(false));
    }

    public void select(@Nullable SortOption selected) {
        for (Map.Entry<SortOption, TextView> entry : rows.entrySet()) {
            boolean on = entry.getKey() == selected;
            TextView row = entry.getValue();
            row.setSelected(on);
            TextViewCompat.setCompoundDrawablesRelativeWithIntrinsicBounds(row, 0, 0,
                    on ? R.drawable.ic_check_small : 0, 0);
        }
    }

    public boolean isShown() {
        return panel.getVisibility() == View.VISIBLE;
    }

    public void show(boolean shown) {
        if (shown == isShown()) {
            return;
        }
        panel.setVisibility(shown ? View.VISIBLE : View.GONE);
        if (shown) {
            panel.setAlpha(0f);
            panel.animate().alpha(1f).setDuration(ViewAnimations.DURATION_SHORT).start();
        }
        listener.onSortPanelShown(shown);
    }
}
