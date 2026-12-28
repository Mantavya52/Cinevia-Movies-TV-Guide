package com.example.reelgood.ui.splash;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.example.reelgood.R;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Brand-coloured sparks and a soft glow that follows the finger. Redraws only while something
 * moves, and draws no sparks when the user turned animations off.
 */
public class SparksView extends View {

    private static final int BURST_SIZE = 26;
    private static final int MAX_SPARKS = 160;
    private static final float LIFE_SECONDS = 0.9f;
    /** Longest step per frame, so a dropped frame doesn't make sparks jump. */
    private static final float MAX_STEP_SECONDS = 0.05f;
    /** Share of the remaining way the glow moves per frame. */
    private static final float GLOW_EASING = 0.15f;
    private static final int GLOW_ALPHA = 70;

    private static final class Spark {
        float x;
        float y;
        float speedX;
        float speedY;
        float radius;
        float life = LIFE_SECONDS;
        int color;
    }

    private final List<Spark> sparks = new ArrayList<>();
    private final Random random = new Random();
    private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] colors;
    private final float sparkRadius;
    private final float sparkSpeed;
    private final float glowRadius;

    private float glowX;
    private float glowY;
    private float glowTargetX;
    private float glowTargetY;
    private long lastFrame;

    public SparksView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        int magenta = ContextCompat.getColor(context, R.color.cinevia_magenta);
        colors = new int[]{magenta, ContextCompat.getColor(context, R.color.cinevia_orange),
                ContextCompat.getColor(context, R.color.white)};
        sparkRadius = getResources().getDimension(R.dimen.splash_spark_radius);
        sparkSpeed = getResources().getDimension(R.dimen.splash_spark_speed);
        glowRadius = getResources().getDimension(R.dimen.splash_glow_radius);
        glowPaint.setShader(new RadialGradient(0f, 0f, glowRadius,
                ColorUtils.setAlphaComponent(magenta, GLOW_ALPHA),
                ColorUtils.setAlphaComponent(magenta, 0), Shader.TileMode.CLAMP));
    }

    /** A ring of sparks flying out of a point. */
    public void burst(float x, float y) {
        add(x, y, BURST_SIZE, 1f);
    }

    /** A few slow sparks behind a moving finger. */
    public void trail(float x, float y) {
        add(x, y, 2, 0.35f);
    }

    private void add(float x, float y, int count, float speedShare) {
        glowTargetX = x;
        glowTargetY = y;
        if (ValueAnimator.areAnimatorsEnabled()) {
            for (int i = 0; i < count && sparks.size() < MAX_SPARKS; i++) {
                double angle = random.nextDouble() * 2 * Math.PI;
                float speed = sparkSpeed * speedShare * (0.3f + 0.7f * random.nextFloat());
                Spark spark = new Spark();
                spark.x = x;
                spark.y = y;
                spark.speedX = (float) Math.cos(angle) * speed;
                spark.speedY = (float) Math.sin(angle) * speed;
                spark.radius = sparkRadius * (0.4f + 0.6f * random.nextFloat());
                spark.color = colors[random.nextInt(colors.length)];
                sparks.add(spark);
            }
        } else {
            glowX = x;
            glowY = y;
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        glowX = glowTargetX = width / 2f;
        glowY = glowTargetY = height / 2f;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        long now = SystemClock.uptimeMillis();
        float step = Math.min((now - lastFrame) / 1000f, MAX_STEP_SECONDS);
        lastFrame = now;

        glowX += (glowTargetX - glowX) * GLOW_EASING;
        glowY += (glowTargetY - glowY) * GLOW_EASING;
        canvas.save();
        canvas.translate(glowX, glowY);
        canvas.drawCircle(0f, 0f, glowRadius, glowPaint);
        canvas.restore();

        for (Iterator<Spark> iterator = sparks.iterator(); iterator.hasNext(); ) {
            Spark spark = iterator.next();
            spark.life -= step;
            if (spark.life <= 0f) {
                iterator.remove();
                continue;
            }
            spark.x += spark.speedX * step;
            spark.y += spark.speedY * step;
            float left = spark.life / LIFE_SECONDS;
            sparkPaint.setColor(ColorUtils.setAlphaComponent(spark.color, Math.round(255 * left)));
            canvas.drawCircle(spark.x, spark.y, spark.radius * (0.5f + 0.5f * left), sparkPaint);
        }

        boolean glowMoving = Math.hypot(glowTargetX - glowX, glowTargetY - glowY) > 1;
        if (!sparks.isEmpty() || glowMoving) {
            postInvalidateOnAnimation();
        }
    }
}
