package com.example.reelgood.ui.base;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Common parent for every screen.
 * Turns on edge-to-edge drawing and offers {@link #applySystemBarPadding(View)} so content
 * never hides behind the status bar or the gesture/navigation bar.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
    }

    /**
     * Pads {@code root} by the system bar sizes, on top of the padding already set in XML.
     */
    protected void applySystemBarPadding(@NonNull View root) {
        final int startLeft = root.getPaddingLeft();
        final int startTop = root.getPaddingTop();
        final int startRight = root.getPaddingRight();
        final int startBottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(startLeft + bars.left, startTop + bars.top,
                    startRight + bars.right, startBottom + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
