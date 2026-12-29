package com.example.reelgood.ui.common;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.reelgood.R;

/**
 * Two-tab bar ({@code layout_tab_bar}): selected label is white, the other grey, and the magenta
 * bar slides under the selected tab.
 */
public final class TabBarController {

    public interface Listener {
        void onTabSelected(int index);
    }

    private final TextView[] tabs = new TextView[2];
    private final View indicator;
    private int selected = -1;

    public TabBarController(@NonNull View bar, @StringRes int first, @StringRes int second,
                            @NonNull Listener listener) {
        tabs[0] = bar.findViewById(R.id.tab_first);
        tabs[1] = bar.findViewById(R.id.tab_second);
        indicator = bar.findViewById(R.id.tab_indicator);
        tabs[0].setText(first);
        tabs[1].setText(second);
        for (int i = 0; i < tabs.length; i++) {
            int index = i;
            tabs[i].setOnClickListener(v -> {
                if (index != selected) {
                    select(index, true);
                    listener.onTabSelected(index);
                }
            });
        }
        // The indicator is half the bar wide; place it once the bar has a size.
        bar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int width = (r - l) / 2;
            ViewGroup.LayoutParams params = indicator.getLayoutParams();
            if (params.width != width) {
                params.width = width;
                indicator.setLayoutParams(params);
                indicator.setTranslationX(offsetFor(selected, width));
            }
        });
    }

    public int getSelected() {
        return selected;
    }

    /** Changes the second label (e.g. "Matches (3)"). */
    public void setSecondText(@NonNull CharSequence text) {
        tabs[1].setText(text);
    }

    public void select(int index, boolean animate) {
        selected = index;
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setSelected(i == index);
        }
        float target = offsetFor(index, indicator.getLayoutParams().width);
        indicator.animate().cancel();
        if (animate) {
            indicator.animate()
                    .translationX(target)
                    .setDuration(ViewAnimations.DURATION_SHORT)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .start();
        } else {
            indicator.setTranslationX(target);
        }
    }

    private float offsetFor(int index, int width) {
        if (index <= 0) {
            return 0f;
        }
        boolean rtl = indicator.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        return rtl ? -width : width;
    }
}
