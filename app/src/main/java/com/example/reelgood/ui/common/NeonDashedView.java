package com.example.reelgood.ui.common;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.reelgood.R;

/**
 * Draws a glowing dashed outline ("neon" style) used in the onboarding and empty-state art.
 * <ul>
 *     <li>{@code rect}: rounded rectangle around the view bounds</li>
 *     <li>{@code cornerLeft}: L-shape – down the left edge, then right along the bottom</li>
 *     <li>{@code cornerRight}: mirrored L-shape – down the right edge, then left along the bottom</li>
 * </ul>
 */
public class NeonDashedView extends View {

    private static final int SHAPE_RECT = 0;
    private static final int SHAPE_CORNER_LEFT = 1;
    private static final int SHAPE_CORNER_RIGHT = 2;

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    private int shape;
    private float cornerRadius;
    private float glowRadius;

    public NeonDashedView(@NonNull Context context) {
        this(context, null);
    }

    public NeonDashedView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.NeonDashedView);
        int color = a.getColor(R.styleable.NeonDashedView_neonColor,
                ContextCompat.getColor(context, R.color.rg_accent_orange));
        float stroke = a.getDimension(R.styleable.NeonDashedView_neonStrokeWidth,
                getResources().getDimension(R.dimen.neon_stroke));
        float dash = a.getDimension(R.styleable.NeonDashedView_neonDashLength,
                getResources().getDimension(R.dimen.neon_dash));
        float gap = a.getDimension(R.styleable.NeonDashedView_neonGapLength,
                getResources().getDimension(R.dimen.neon_gap));
        glowRadius = a.getDimension(R.styleable.NeonDashedView_neonGlowRadius,
                getResources().getDimension(R.dimen.neon_glow));
        cornerRadius = a.getDimension(R.styleable.NeonDashedView_neonCornerRadius,
                getResources().getDimension(R.dimen.radius_m));
        shape = a.getInt(R.styleable.NeonDashedView_neonShape, SHAPE_RECT);
        a.recycle();

        DashPathEffect dashEffect = new DashPathEffect(new float[]{dash, gap}, 0);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(stroke);
        linePaint.setColor(color);
        linePaint.setPathEffect(dashEffect);
        linePaint.setStrokeCap(Paint.Cap.ROUND);

        // Wider, blurred copy of the line drawn underneath creates the glow.
        glowPaint.set(linePaint);
        glowPaint.setStrokeWidth(stroke * 2.2f);
        glowPaint.setAlpha(140);
        if (glowRadius > 0) {
            glowPaint.setMaskFilter(new BlurMaskFilter(glowRadius, BlurMaskFilter.Blur.NORMAL));
            // BlurMaskFilter is only supported with software rendering.
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        buildPath(w, h);
    }

    private void buildPath(int w, int h) {
        // Keep the line (and its glow) fully inside the view.
        float inset = linePaint.getStrokeWidth() / 2f + glowRadius;
        float left = inset;
        float top = inset;
        float right = w - inset;
        float bottom = h - inset;

        path.reset();
        switch (shape) {
            case SHAPE_CORNER_LEFT:
                path.moveTo(left, top);
                path.lineTo(left, bottom - cornerRadius);
                path.quadTo(left, bottom, left + cornerRadius, bottom);
                path.lineTo(right, bottom);
                break;
            case SHAPE_CORNER_RIGHT:
                path.moveTo(right, top);
                path.lineTo(right, bottom - cornerRadius);
                path.quadTo(right, bottom, right - cornerRadius, bottom);
                path.lineTo(left, bottom);
                break;
            case SHAPE_RECT:
            default:
                rect.set(left, top, right, bottom);
                path.addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW);
                break;
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (glowRadius > 0) {
            canvas.drawPath(path, glowPaint);
        }
        canvas.drawPath(path, linePaint);
    }
}
