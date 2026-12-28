package com.example.reelgood.ui.common;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.google.android.material.slider.RangeSlider;

import java.util.Arrays;
import java.util.List;

/**
 * "Filters" panel ({@code layout_filter_panel}): TMDB Rating and Release Year ranges, plus an
 * optional Movies & TV / Movies / TV choice. Changes apply only when "Set" is tapped.
 */
public final class FilterPanelController {

    public interface Listener {
        /** @param scope the picked type, or null when the panel has no type choice */
        void onFiltersSet(@NonNull FilterState filters, @Nullable BrowseQuery.Scope scope);

        void onFilterPanelShown(boolean shown);
    }

    private final View panel;
    private final Listener listener;
    private final RangeSlider score;
    private final RangeSlider year;
    private final TextView scoreValue;
    private final TextView yearValue;
    private final boolean withType;
    private final TextView[] typeOptions = new TextView[3];
    private static final BrowseQuery.Scope[] TYPES = {
            BrowseQuery.Scope.BOTH, BrowseQuery.Scope.MOVIES, BrowseQuery.Scope.TV};
    private BrowseQuery.Scope scope = BrowseQuery.Scope.BOTH;

    public FilterPanelController(@NonNull View panel, boolean withType,
                                 @NonNull Listener listener) {
        this.panel = panel;
        this.listener = listener;
        this.withType = withType;
        score = panel.findViewById(R.id.filter_score_slider);
        year = panel.findViewById(R.id.filter_year_slider);
        scoreValue = panel.findViewById(R.id.filter_score_value);
        yearValue = panel.findViewById(R.id.filter_year_value);

        score.setValueFrom(FilterState.MIN_SCORE);
        score.setValueTo(FilterState.MAX_SCORE);
        year.setValueFrom(FilterState.MIN_YEAR);
        year.setValueTo(FilterState.maxYearLimit());
        score.addOnChangeListener((slider, value, fromUser) -> showRating(scoreValue, slider));
        year.addOnChangeListener((slider, value, fromUser) -> showRange(yearValue, slider));

        View typeGroup = panel.findViewById(R.id.filter_type_group);
        typeGroup.setVisibility(withType ? View.VISIBLE : View.GONE);
        typeOptions[0] = panel.findViewById(R.id.filter_type_all);
        typeOptions[1] = panel.findViewById(R.id.filter_type_movies);
        typeOptions[2] = panel.findViewById(R.id.filter_type_tv);
        for (int i = 0; i < typeOptions.length; i++) {
            BrowseQuery.Scope option = TYPES[i];
            typeOptions[i].setOnClickListener(v -> selectType(option));
        }

        panel.findViewById(R.id.filter_close).setOnClickListener(v -> show(false));
        panel.findViewById(R.id.filter_set).setOnClickListener(v -> {
            listener.onFiltersSet(current(), withType ? scope : null);
            show(false);
        });
        bind(FilterState.any(), BrowseQuery.Scope.BOTH);
    }

    /** Puts the sliders (and type) back to the applied values, e.g. when reopening. */
    public void bind(@NonNull FilterState filters, @Nullable BrowseQuery.Scope type) {
        score.setValues(Arrays.asList((float) filters.getMinScore(), (float) filters.getMaxScore()));
        year.setValues(Arrays.asList((float) filters.getMinYear(), (float) filters.getMaxYear()));
        showRating(scoreValue, score);
        showRange(yearValue, year);
        selectType(type == null ? BrowseQuery.Scope.BOTH : type);
    }

    private void selectType(BrowseQuery.Scope type) {
        scope = type;
        for (int i = 0; i < typeOptions.length; i++) {
            typeOptions[i].setSelected(TYPES[i] == type);
        }
    }

    @NonNull
    private FilterState current() {
        List<Float> s = score.getValues();
        List<Float> y = year.getValues();
        return new FilterState(Math.round(s.get(0)), Math.round(s.get(1)),
                Math.round(y.get(0)), Math.round(y.get(1)));
    }

    private static void showRange(TextView label, RangeSlider slider) {
        List<Float> values = slider.getValues();
        label.setText(label.getContext().getString(R.string.filter_range,
                Math.round(values.get(0)), Math.round(values.get(1))));
    }

    /** The slider runs 0–100 (the score); it is shown as the TMDB rating, 0.0–10.0. */
    private static void showRating(TextView label, RangeSlider slider) {
        List<Float> values = slider.getValues();
        label.setText(label.getContext().getString(R.string.filter_rating_range,
                Ratings.of(Math.round(values.get(0))), Ratings.of(Math.round(values.get(1)))));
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
        listener.onFilterPanelShown(shown);
    }
}
