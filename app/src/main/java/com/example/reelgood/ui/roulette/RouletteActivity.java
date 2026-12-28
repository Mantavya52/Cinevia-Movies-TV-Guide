package com.example.reelgood.ui.roulette;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.reelgood.R;
import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.remote.TmdbImages;
import com.example.reelgood.ui.base.NavActivity;
import com.example.reelgood.ui.common.FilterPanelController;
import com.example.reelgood.ui.common.Images;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.Ratings;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.common.ViewAnimations;

import java.util.ArrayList;
import java.util.List;

/**
 * Roulette: pick filters, tap Spin, and the wheel spins until a random title on the user's
 * services comes back; then its poster card shows. "Spin Again" picks another.
 */
public class RouletteActivity extends NavActivity {

    /** One full turn while waiting; the last turn slows down onto the result. */
    private static final long TURN_MS = 700L;
    private static final long LAST_TURN_MS = 1400L;

    private RouletteViewModel viewModel;
    private ImageView wheel;
    private View result;
    private TextView message;
    private TextView spin;
    private View filtersButton;
    private FilterPanelController filterPanel;
    private boolean turning;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_roulette);
        applySystemBarPadding(findViewById(R.id.roulette_root));
        setUpBottomNav(findViewById(R.id.roulette_bottom_nav));
        new ToolbarController(findViewById(R.id.roulette_toolbar))
                .setTitle(R.string.roulette_title)
                .setNavigation(R.drawable.ic_back, R.string.action_back, v -> finish());

        viewModel = new ViewModelProvider(this).get(RouletteViewModel.class);
        wheel = findViewById(R.id.roulette_wheel);
        result = findViewById(R.id.roulette_result);
        message = findViewById(R.id.roulette_message);
        spin = findViewById(R.id.roulette_spin);
        filtersButton = findViewById(R.id.roulette_filters);

        filterPanel = new FilterPanelController(findViewById(R.id.roulette_filter_panel), true,
                new FilterPanelController.Listener() {
                    @Override
                    public void onFiltersSet(@NonNull FilterState filters,
                                             @Nullable BrowseQuery.Scope scope) {
                        viewModel.setFilters(filters,
                                scope != null ? scope : BrowseQuery.Scope.BOTH);
                    }

                    @Override
                    public void onFilterPanelShown(boolean shown) {
                        filtersButton.setVisibility(shown ? View.GONE : View.VISIBLE);
                        if (shown) {
                            filterPanel.bind(viewModel.getFilters(), viewModel.getScope());
                        }
                    }
                });
        filtersButton.setOnClickListener(v -> filterPanel.show(true));
        spin.setOnClickListener(v -> {
            filterPanel.show(false);
            viewModel.spin();
        });

        viewModel.getState().observe(this, this::render);
    }

    @Override
    protected void onDestroy() {
        // Leaving mid-spin: without this the wheel would keep starting new turns.
        turning = false;
        wheel.animate().setListener(null).cancel();
        super.onDestroy();
    }

    private void render(@NonNull RouletteViewModel.State state) {
        spin.setEnabled(state.phase != RouletteViewModel.Phase.SPINNING);
        spin.setText(state.phase == RouletteViewModel.Phase.RESULT
                ? R.string.roulette_spin_again : R.string.roulette_spin);
        switch (state.phase) {
            case SPINNING:
                result.setVisibility(View.GONE);
                message.setVisibility(View.GONE);
                wheel.setVisibility(View.VISIBLE);
                startTurning();
                break;
            case RESULT:
                stopTurning(() -> showResult(state.pick));
                break;
            case NONE:
            case FAILED:
                stopTurning(() -> {
                    message.setText(state.phase == RouletteViewModel.Phase.NONE
                            ? R.string.roulette_none : R.string.error_load);
                    message.setVisibility(View.VISIBLE);
                });
                break;
            case IDLE:
            default:
                break;
        }
    }

    /** Spins the wheel one turn at a time until the result arrives. */
    private void startTurning() {
        if (turning) {
            return;
        }
        turning = true;
        turnOnce();
    }

    private void turnOnce() {
        wheel.animate()
                .rotationBy(360f)
                .setDuration(TURN_MS)
                .setInterpolator(new LinearInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (turning) {
                            turnOnce();
                        }
                    }
                })
                .start();
    }

    /** A last, slowing turn, then {@code then}. Runs {@code then} at once if not spinning. */
    private void stopTurning(@NonNull Runnable then) {
        if (!turning) {
            then.run();
            return;
        }
        turning = false;
        wheel.animate().cancel();
        wheel.animate()
                .rotationBy(360f + 180f)
                .setDuration(LAST_TURN_MS)
                .setInterpolator(new DecelerateInterpolator(2f))
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        then.run();
                    }
                })
                .start();
    }

    private void showResult(@Nullable MediaItem pick) {
        if (pick == null) {
            return;
        }
        ImageView poster = findViewById(R.id.roulette_poster);
        poster.setClipToOutline(true);
        Images.load(poster, TmdbImages.poster(pick.getPosterPath(),
                getResources().getDimensionPixelSize(R.dimen.roulette_result_poster_width)));
        ((TextView) findViewById(R.id.roulette_title)).setText(pick.getTitle());
        List<String> meta = new ArrayList<>();
        meta.add(getString(pick.isTvShow() ? R.string.filter_type_tv : R.string.filter_type_movies));
        if (pick.getYear() != null) {
            meta.add(String.valueOf(pick.getYear()));
        }
        String rating = Ratings.of(pick.getScore());
        if (rating != null) {
            meta.add(getString(R.string.rating_meta, rating));
        }
        ((TextView) findViewById(R.id.roulette_meta)).setText(String.join(" · ", meta));
        View.OnClickListener open = v -> Navigator.details(this, pick);
        poster.setOnClickListener(open);
        findViewById(R.id.roulette_view).setOnClickListener(open);
        wheel.setVisibility(View.INVISIBLE);
        ViewAnimations.fadeIn(result);
    }
}
