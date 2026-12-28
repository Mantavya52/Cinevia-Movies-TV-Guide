package com.example.reelgood.ui.common;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.reelgood.R;

/** Small wrapper around the included {@code layout_toolbar} so screens configure it in one line. */
public final class ToolbarController {

    private final TextView title;
    private final ImageButton navButton;
    private final ImageButton action;

    public ToolbarController(@NonNull View toolbar) {
        title = toolbar.findViewById(R.id.toolbar_title);
        navButton = toolbar.findViewById(R.id.toolbar_nav);
        action = toolbar.findViewById(R.id.toolbar_action);
    }

    public ToolbarController setTitle(@StringRes int titleRes) {
        title.setText(titleRes);
        return this;
    }

    /** Shows the icon button on the right (e.g. Search Party). */
    public ToolbarController setAction(@DrawableRes int iconRes, @StringRes int contentDescriptionRes,
                                       @NonNull View.OnClickListener onClick) {
        action.setImageResource(iconRes);
        action.setContentDescription(action.getContext().getString(contentDescriptionRes));
        action.setOnClickListener(onClick);
        action.setVisibility(View.VISIBLE);
        return this;
    }

    public ToolbarController setTitle(@NonNull CharSequence text) {
        title.setText(text);
        return this;
    }

    /** Shows the round button on the left (e.g. close or back). */
    public ToolbarController setNavigation(@DrawableRes int iconRes,
                                           @StringRes int contentDescriptionRes,
                                           @NonNull View.OnClickListener onClick) {
        navButton.setImageResource(iconRes);
        navButton.setContentDescription(navButton.getContext().getString(contentDescriptionRes));
        navButton.setOnClickListener(onClick);
        navButton.setVisibility(View.VISIBLE);
        return this;
    }
}
