package com.example.reelgood.ui.welcome;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.main.MainActivity;
import com.example.reelgood.ui.splash.SparksView;

/**
 * Last onboarding screen. "Get Started" marks onboarding done and opens home. The logo throws
 * sparks when the page opens and on every tap.
 */
public class GetStartedActivity extends BaseActivity {

    private static final float START_SCALE = 0.8f;
    private static final long POP_MS = 450L;

    private SparksView sparks;
    private View logo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_started);
        applySystemBarPadding(findViewById(R.id.ready_root));
        sparks = findViewById(R.id.ready_sparks);
        logo = findViewById(R.id.ready_logo);
        findViewById(R.id.ready_button).setOnClickListener(v -> openHome());
        logo.setOnClickListener(v -> celebrate());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Posted: after a rotation the logo has no position yet.
        logo.post(this::celebrate);
    }

    private void openHome() {
        UserPreferences.getInstance().setOnboarded(true);
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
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
