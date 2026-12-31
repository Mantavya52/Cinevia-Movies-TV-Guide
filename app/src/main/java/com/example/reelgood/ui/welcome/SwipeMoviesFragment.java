package com.example.reelgood.ui.welcome;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.reelgood.R;

/**
 * Welcome screen 12: drag movie ideas right (yes) or left (no), or use the thumbs. The cards
 * start over after the last one. Two card views take turns being on top.
 */
public class SwipeMoviesFragment extends BaseWelcomeFragment {

    /** Same order as R.array.welcome_swipe_ideas. */
    private static final int[] ICONS = {
            R.drawable.ic_welcome_rocket,
            R.drawable.ic_welcome_question,
            R.drawable.ic_welcome_heart,
            R.drawable.ic_welcome_moon,
            R.drawable.ic_welcome_bolt,
            R.drawable.ic_welcome_smile,
            R.drawable.ic_welcome_mountain,
    };

    private static final float MAX_TILT = 16f;
    private static final float BACK_SCALE = 0.92f;
    /** Share of the page width a card must be dragged to count as an answer. */
    private static final float ANSWER_SHARE = 0.25f;
    private static final long FLY_MS = 260L;

    private View page;
    private View front;
    private View back;
    private TextView liked;
    private boolean flying;
    private float downX;

    public SwipeMoviesFragment() {
        super(R.layout.fragment_welcome_swipe);
    }

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.SWIPE;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        page = view;
        front = view.findViewById(R.id.swipe_card_front);
        back = view.findViewById(R.id.swipe_card_back);
        liked = view.findViewById(R.id.swipe_liked);
        flying = false;
        front.setClipToOutline(true);
        back.setClipToOutline(true);
        view.findViewById(R.id.swipe_button_yes).setOnClickListener(v -> answer(true));
        view.findViewById(R.id.swipe_button_no).setOnClickListener(v -> answer(false));

        bind(front, viewModel.getSwipedCount());
        prepareCards();
    }

    /** Front card takes touches; the next idea waits behind it, a little smaller. */
    @SuppressLint("ClickableViewAccessibility") // The thumb buttons do the same without dragging.
    private void prepareCards() {
        front.setOnTouchListener((card, event) -> onDrag(event));
        back.setOnTouchListener(null);
        bind(back, viewModel.getSwipedCount() + 1);
        place(back, 0f);
        place(front, 0f);
        front.setScaleX(1f);
        front.setScaleY(1f);
        liked.setText(getString(R.string.welcome_swipe_liked, viewModel.getLikedCount()));
    }

    private void bind(@NonNull View card, int position) {
        String[] ideas = getResources().getStringArray(R.array.welcome_swipe_ideas);
        int index = position % ICONS.length;
        card.setContentDescription(ideas[index]);
        ((TextView) card.findViewById(R.id.swipe_name)).setText(ideas[index]);
        ((ImageView) card.findViewById(R.id.swipe_icon)).setImageResource(ICONS[index]);
    }

    private boolean onDrag(@NonNull MotionEvent event) {
        if (flying) {
            return true;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                front.animate().cancel();
                // Raw position: the card itself moves under the finger.
                downX = event.getRawX() - front.getTranslationX();
                return true;
            case MotionEvent.ACTION_MOVE:
                place(front, event.getRawX() - downX);
                return true;
            case MotionEvent.ACTION_UP:
                float moved = front.getTranslationX();
                if (Math.abs(moved) > pageWidth() * ANSWER_SHARE) {
                    answer(moved > 0f);
                } else {
                    slideFront(0f, null);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                slideFront(0f, null);
                return true;
            default:
                return true;
        }
    }

    /** Moves a card sideways; tilt, YES / NO labels and the card behind follow along. */
    private void place(@NonNull View card, float x) {
        float share = Math.max(-1f, Math.min(1f, x / (pageWidth() * ANSWER_SHARE)));
        card.setTranslationX(x);
        card.setRotation(x / pageWidth() * MAX_TILT);
        card.findViewById(R.id.swipe_yes).setAlpha(Math.max(0f, share));
        card.findViewById(R.id.swipe_no).setAlpha(Math.max(0f, -share));
        float scale = BACK_SCALE + (1f - BACK_SCALE) * Math.abs(share);
        back.setScaleX(scale);
        back.setScaleY(scale);
    }

    private void answer(boolean yes) {
        if (flying) {
            return;
        }
        flying = true;
        slideFront(pageWidth() * (yes ? 1.3f : -1.3f), () -> {
            if (getView() == null) {
                return;
            }
            viewModel.swipe(yes);
            back.bringToFront();
            View next = back;
            back = front;
            front = next;
            prepareCards();
            flying = false;
        });
    }

    private void slideFront(float x, @Nullable Runnable onEnd) {
        View card = front;
        card.animate().translationX(x).setDuration(FLY_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .setUpdateListener(animation -> place(card, card.getTranslationX()))
                .withEndAction(onEnd).start();
    }

    private float pageWidth() {
        return Math.max(1f, page.getWidth());
    }
}
