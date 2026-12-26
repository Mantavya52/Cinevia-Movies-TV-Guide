package com.example.reelgood.ui.common;

import android.animation.ArgbEvaluator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.reelgood.R;

/**
 * Vertical column of dots that follows a pager.
 * Call {@link #onPageScrolled(int, float)} from the pager callback; colours blend smoothly
 * between the current and next dot while the user drags.
 */
public class PageIndicatorView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArgbEvaluator argbEvaluator = new ArgbEvaluator();

    private final float dotSize;
    private final float dotGap;
    private final int dotColor;
    private final int dotSelectedColor;
    private int dotCount;

    private int position;
    private float positionOffset;

    public PageIndicatorView(@NonNull Context context) {
        this(context, null);
    }

    public PageIndicatorView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.PageIndicatorView);
        dotSize = a.getDimension(R.styleable.PageIndicatorView_dotSize,
                getResources().getDimension(R.dimen.intro_dot_size));
        dotGap = a.getDimension(R.styleable.PageIndicatorView_dotGap,
                getResources().getDimension(R.dimen.intro_dot_gap));
        dotColor = a.getColor(R.styleable.PageIndicatorView_dotColor,
                ContextCompat.getColor(context, R.color.rg_surface_button));
        dotSelectedColor = a.getColor(R.styleable.PageIndicatorView_dotSelectedColor,
                ContextCompat.getColor(context, R.color.white));
        dotCount = a.getInt(R.styleable.PageIndicatorView_dotCount, 0);
        a.recycle();
    }

    public void setDotCount(int count) {
        dotCount = count;
        requestLayout();
        invalidate();
    }

    /** Mirrors ViewPager2.OnPageChangeCallback#onPageScrolled. */
    public void onPageScrolled(int position, float positionOffset) {
        this.position = position;
        this.positionOffset = positionOffset;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = (int) Math.ceil(dotSize) + getPaddingLeft() + getPaddingRight();
        int height = (int) Math.ceil(dotCount * dotSize + Math.max(0, dotCount - 1) * dotGap)
                + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(resolveSize(width, widthMeasureSpec), resolveSize(height, heightMeasureSpec));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float radius = dotSize / 2f;
        float cx = getPaddingLeft() + radius;
        for (int i = 0; i < dotCount; i++) {
            float cy = getPaddingTop() + radius + i * (dotSize + dotGap);
            paint.setColor(colorFor(i));
            canvas.drawCircle(cx, cy, radius, paint);
        }
    }

    /** How "selected" dot i is right now (1 = fully selected), blended by scroll offset. */
    private int colorFor(int index) {
        float selectedness;
        if (index == position) {
            selectedness = 1f - positionOffset;
        } else if (index == position + 1) {
            selectedness = positionOffset;
        } else {
            selectedness = 0f;
        }
        return (int) argbEvaluator.evaluate(selectedness, dotColor, dotSelectedColor);
    }
}
