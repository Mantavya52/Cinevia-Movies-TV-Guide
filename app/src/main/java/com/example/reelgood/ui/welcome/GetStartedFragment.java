package com.example.reelgood.ui.welcome;

import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.ui.splash.SparksView;

/** Welcome screen 13: the logo throws sparks when the page opens and on every tap. */
public class GetStartedFragment extends BaseWelcomeFragment {

    private static final float START_SCALE = 0.8f;
    private static final long POP_MS = 450L;

    private SparksView sparks;
    private View logo;

    public GetStartedFragment() {
        super(R.layout.fragment_welcome_ready);
    }

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.READY;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sparks = view.findViewById(R.id.ready_sparks);
        logo = view.findViewById(R.id.ready_logo);
        logo.setOnClickListener(v -> celebrate());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Posted: after a rotation the logo has no position yet.
        logo.post(this::celebrate);
    }

    private void celebrate() {
        int[] sparksAt = new int[2];
        int[] logoAt = new int[2];
        sparks.getLocationInWindow(sparksAt);
        logo.getLocationInWindow(logoAt);
        sparks.burst(logoAt[0] - sparksAt[0] + logo.getWidth() / 2f,
                logoAt[1] - sparksAt[1] + logo.getHeight() / 2f);

        logo.animate().cancel();
        logo.setScaleX(START_SCALE);
        logo.setScaleY(START_SCALE);
        logo.animate().scaleX(1f).scaleY(1f).setDuration(POP_MS)
                .setInterpolator(new OvershootInterpolator(2.5f)).start();
    }
}
