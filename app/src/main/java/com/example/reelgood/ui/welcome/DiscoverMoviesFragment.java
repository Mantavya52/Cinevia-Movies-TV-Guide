package com.example.reelgood.ui.welcome;

import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;

/** Welcome screen 11: movie cards that fan out, and shuffle again when tapped. */
public class DiscoverMoviesFragment extends BaseWelcomeFragment {

    private static final float TILT = 10f;
    private static final float SIDE_SCALE = 0.9f;
    private static final long CLOSE_MS = 180L;
    private static final long OPEN_MS = 500L;

    private View left;
    private View right;
    private View main;
    private float fan;

    public DiscoverMoviesFragment() {
        super(R.layout.fragment_welcome_discover);
    }

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.DISCOVER;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        left = view.findViewById(R.id.discover_card_left);
        right = view.findViewById(R.id.discover_card_right);
        main = view.findViewById(R.id.discover_card_main);
        fan = getResources().getDimension(R.dimen.welcome_art_fan);
        left.setScaleX(SIDE_SCALE);
        left.setScaleY(SIDE_SCALE);
        right.setScaleX(SIDE_SCALE);
        right.setScaleY(SIDE_SCALE);
        view.findViewById(R.id.discover_art).setOnClickListener(v -> shuffle());
    }

    /** Runs when the page becomes the visible one. */
    @Override
    public void onResume() {
        super.onResume();
        open();
    }

    private void shuffle() {
        move(left, 0f, 0f, CLOSE_MS, this::open);
        move(right, 0f, 0f, CLOSE_MS, null);
        main.animate().cancel();
        main.setRotation(0f);
        main.animate().rotation(360f).setDuration(CLOSE_MS + OPEN_MS).start();
    }

    private void open() {
        move(left, -fan, -TILT, OPEN_MS, null);
        move(right, fan, TILT, OPEN_MS, null);
    }

    private static void move(@NonNull View card, float x, float rotation, long duration,
                             @Nullable Runnable onEnd) {
        card.animate().translationX(x).rotation(rotation).setDuration(duration)
                .setInterpolator(new OvershootInterpolator(1.2f)).withEndAction(onEnd).start();
    }
}
