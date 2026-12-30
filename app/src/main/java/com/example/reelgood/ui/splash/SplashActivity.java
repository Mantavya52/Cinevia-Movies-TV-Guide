package com.example.reelgood.ui.splash;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.main.MainActivity;
import com.example.reelgood.ui.welcome.WelcomeActivity;

/**
 * Animated, touchable logo shown when the app starts. Dragging tilts the logo and leaves
 * sparks, tapping the logo opens the app at once. Left alone, it opens by itself; it never
 * leaves while a finger is down.
 */
@SuppressLint("CustomSplashScreen") // The system splash can't react to touch; it is left plain.
public class SplashActivity extends BaseActivity {

    /** Time on screen without any touch, and after the last touch. */
    private static final long AUTO_OPEN_MS = 2600L;
    private static final long AFTER_TOUCH_MS = 1200L;

    private static final long MARK_MS = 700L;
    private static final long PLAY_DELAY_MS = 450L;
    private static final long WORDMARK_DELAY_MS = 600L;
    private static final long TAGLINE_DELAY_MS = 850L;
    private static final long HINT_DELAY_MS = 1200L;
    private static final long FADE_MS = 400L;
    private static final long TILT_MS = 120L;
    private static final long SETTLE_MS = 500L;

    private static final float MAX_TILT = 28f;
    private static final float CAMERA_DISTANCE = 8000f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable open = this::openApp;
    private final Runnable introBurst = this::burstFromLogo;

    private SparksView sparks;
    private View logo;
    private View mark;
    private View play;
    private float playParallax;
    private int touchSlop;
    private float downX;
    private float downY;
    /** The finger moved, so lifting it on the logo isn't a tap. */
    private boolean dragged;
    private boolean opened;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Launcher tapped while the app is already open: go back to the screen the user left.
        if (!isTaskRoot()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_splash);
        applySystemBarPadding(findViewById(R.id.splash_content));

        sparks = findViewById(R.id.splash_sparks);
        logo = findViewById(R.id.splash_logo);
        mark = findViewById(R.id.splash_mark);
        play = findViewById(R.id.splash_play);
        playParallax = getResources().getDimension(R.dimen.splash_play_parallax);
        touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();

        logo.setCameraDistance(CAMERA_DISTANCE * getResources().getDisplayMetrics().density);
        logo.setOnClickListener(v -> {
            if (!dragged) {
                openApp();
            }
        });
        if (savedInstanceState == null) {
            playIntro();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(open, AUTO_OPEN_MS);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacksAndMessages(null);
        super.onStop();
    }

    // region Intro

    /** Ribbon spins in, the play triangle pops with sparks, then the name and texts appear. */
    private void playIntro() {
        mark.setAlpha(0f);
        mark.setScaleX(0.4f);
        mark.setScaleY(0.4f);
        mark.setRotation(-90f);
        mark.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f).setDuration(MARK_MS)
                .setInterpolator(new OvershootInterpolator(1.2f)).start();

        play.setScaleX(0f);
        play.setScaleY(0f);
        play.animate().scaleX(1f).scaleY(1f).setStartDelay(PLAY_DELAY_MS).setDuration(FADE_MS)
                .setInterpolator(new OvershootInterpolator(2.5f)).start();
        handler.postDelayed(introBurst, PLAY_DELAY_MS + FADE_MS / 2);

        View wordmark = findViewById(R.id.splash_wordmark);
        wordmark.setTranslationY(getResources().getDimension(R.dimen.splash_intro_slide));
        wordmark.animate().translationY(0f);
        fadeIn(wordmark, WORDMARK_DELAY_MS);
        fadeIn(findViewById(R.id.splash_tagline), TAGLINE_DELAY_MS);
        fadeIn(findViewById(R.id.splash_hint), HINT_DELAY_MS);
    }

    private static void fadeIn(@NonNull View view, long delay) {
        view.setAlpha(0f);
        view.animate().alpha(1f).setStartDelay(delay).setDuration(FADE_MS)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    private void burstFromLogo() {
        int[] position = centerOfLogo();
        sparks.burst(position[0], position[1]);
    }

    // endregion

    // region Touch

    /** Watches every touch here, so the whole screen reacts and the logo stays clickable. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                handler.removeCallbacks(open);
                dragged = false;
                downX = x;
                downY = y;
                sparks.burst(x, y);
                tiltTowards(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                if (Math.hypot(x - downX, y - downY) > touchSlop) {
                    dragged = true;
                }
                if (dragged) {
                    sparks.trail(x, y);
                    tiltTowards(x, y);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                settle();
                handler.removeCallbacks(open);
                handler.postDelayed(open, AFTER_TOUCH_MS);
                break;
            default:
                break;
        }
        return super.dispatchTouchEvent(event);
    }

    /** Leans the logo to the finger; the play triangle moves a bit more, which adds depth. */
    private void tiltTowards(float x, float y) {
        int[] center = centerOfLogo();
        float dx = clamp((x - center[0]) / (sparks.getWidth() / 2f));
        float dy = clamp((y - center[1]) / (sparks.getHeight() / 2f));
        logo.animate().rotationY(dx * MAX_TILT).rotationX(-dy * MAX_TILT)
                .setDuration(TILT_MS).setInterpolator(new DecelerateInterpolator()).start();
        play.animate().translationX(dx * playParallax).translationY(dy * playParallax)
                .setStartDelay(0L).setDuration(TILT_MS)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    /** Springs the logo back to flat. */
    private void settle() {
        logo.animate().rotationX(0f).rotationY(0f).setDuration(SETTLE_MS)
                .setInterpolator(new OvershootInterpolator(2f)).start();
        play.animate().translationX(0f).translationY(0f).setStartDelay(0L)
                .setDuration(SETTLE_MS).setInterpolator(new OvershootInterpolator(2f)).start();
    }

    private static float clamp(float value) {
        return Math.max(-1f, Math.min(1f, value));
    }

    private int[] centerOfLogo() {
        int[] position = new int[2];
        // The brand block doesn't rotate, so its place on screen is stable while tilting.
        View brand = findViewById(R.id.splash_brand);
        brand.getLocationInWindow(position);
        position[0] += brand.getWidth() / 2;
        position[1] += logo.getHeight() / 2;
        return position;
    }

    // endregion

    /** Home when onboarding is done, else the welcome screens. */
    private void openApp() {
        if (opened || isFinishing()) {
            return;
        }
        opened = true;
        handler.removeCallbacksAndMessages(null);
        Class<?> next = UserPreferences.getInstance().isOnboarded()
                ? MainActivity.class : WelcomeActivity.class;
        startActivity(new Intent(this, next), ActivityOptions.makeCustomAnimation(this,
                android.R.anim.fade_in, android.R.anim.fade_out).toBundle());
        finish();
    }
}
