package com.example.reelgood.ui.welcome;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ArrayRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;

import com.example.reelgood.R;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Welcome screen with tappable answers. Each page supplies its texts, icons and item layout;
 * this class lays them out, highlights the picked ones and plays a small bounce on tap.
 */
public abstract class BaseChoiceFragment extends BaseWelcomeFragment {

    /** Column count for answers that flow and wrap like words (language chips). */
    protected static final int FLOW = 0;

    private static final float PRESS_SCALE = 0.94f;
    private static final long BOUNCE_MS = 260L;

    private final List<View> options = new ArrayList<>();

    protected BaseChoiceFragment() {
        super(R.layout.fragment_welcome_choice);
    }

    @ArrayRes
    protected abstract int getTitles();

    /** Second line of each answer, 0 for none. */
    @ArrayRes
    protected int getSubtitles() {
        return 0;
    }

    /** One icon per answer; empty when the item layout has no icon. */
    @NonNull
    @DrawableRes
    protected int[] getIcons() {
        return new int[0];
    }

    @LayoutRes
    protected abstract int getItemLayout();

    protected abstract int getColumns();

    /** Text of the card under the answers, null for none. */
    @Nullable
    protected CharSequence getInfo() {
        return null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        addOptions(view.findViewById(R.id.welcome_options));
        viewModel.getChanges().observe(getViewLifecycleOwner(), version -> render(view));
    }

    private void addOptions(@NonNull ViewGroup parent) {
        options.clear();
        String[] titles = getResources().getStringArray(getTitles());
        String[] subtitles = getSubtitles() == 0
                ? null : getResources().getStringArray(getSubtitles());
        int[] icons = getIcons();
        ViewGroup group = createGroup();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (int i = 0; i < titles.length; i++) {
            View option = inflater.inflate(getItemLayout(), group, false);
            bind(option, titles[i], subtitles == null ? null : subtitles[i],
                    i < icons.length ? icons[i] : 0);
            int index = i;
            option.setOnClickListener(v -> {
                viewModel.pick(getStep(), index);
                bounce(v);
            });
            if (getColumns() != FLOW) {
                option.setLayoutParams(gridParams(i));
            }
            group.addView(option);
            options.add(option);
        }
        parent.addView(group, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    @NonNull
    private ViewGroup createGroup() {
        if (getColumns() == FLOW) {
            ChipGroup flow = new ChipGroup(requireContext());
            flow.setChipSpacing(getResources().getDimensionPixelSize(R.dimen.welcome_gap));
            return flow;
        }
        GridLayout grid = new GridLayout(requireContext());
        grid.setColumnCount(getColumns());
        return grid;
    }

    /** Equal columns with a gap between them, and cells as tall as the tallest in the row. */
    @NonNull
    private GridLayout.LayoutParams gridParams(int index) {
        int gap = getResources().getDimensionPixelSize(R.dimen.welcome_gap);
        int column = index % getColumns();
        GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                GridLayout.spec(index / getColumns(), GridLayout.FILL),
                GridLayout.spec(column, GridLayout.FILL, 1f));
        params.width = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.setGravity(Gravity.FILL);
        params.setMarginStart(column == 0 ? 0 : gap / 2);
        params.setMarginEnd(column == getColumns() - 1 ? 0 : gap / 2);
        params.bottomMargin = gap;
        return params;
    }

    private static void bind(@NonNull View option, @NonNull String title,
                             @Nullable String subtitle, @DrawableRes int icon) {
        ((TextView) option.findViewById(R.id.welcome_option_title)).setText(title);
        TextView second = option.findViewById(R.id.welcome_option_subtitle);
        if (second != null) {
            // "English / English" would only repeat itself.
            boolean show = subtitle != null && !subtitle.equals(title);
            second.setVisibility(show ? View.VISIBLE : View.GONE);
            second.setText(subtitle);
        }
        ImageView image = option.findViewById(R.id.welcome_option_icon);
        if (image != null && icon != 0) {
            image.setImageResource(icon);
            image.setImageTintList(AppCompatResources.getColorStateList(
                    option.getContext(), R.color.welcome_icon_tint));
        }
    }

    private void render(@NonNull View root) {
        for (int i = 0; i < options.size(); i++) {
            options.get(i).setSelected(viewModel.isPicked(getStep(), i));
        }
        CharSequence text = getInfo();
        TextView info = root.findViewById(R.id.welcome_info);
        info.setVisibility(text == null ? View.GONE : View.VISIBLE);
        info.setText(text);
    }

    private static void bounce(@NonNull View view) {
        view.animate().cancel();
        view.setScaleX(PRESS_SCALE);
        view.setScaleY(PRESS_SCALE);
        view.animate().scaleX(1f).scaleY(1f).setDuration(BOUNCE_MS)
                .setInterpolator(new OvershootInterpolator(3f)).start();
    }
}
