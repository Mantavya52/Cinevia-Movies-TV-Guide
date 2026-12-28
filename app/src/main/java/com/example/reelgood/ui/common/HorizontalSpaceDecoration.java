package com.example.reelgood.ui.common;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/** Adds a fixed gap between the items of a horizontal list (not before the first one). */
public class HorizontalSpaceDecoration extends RecyclerView.ItemDecoration {

    private final int spacePx;

    public HorizontalSpaceDecoration(int spacePx) {
        this.spacePx = spacePx;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        if (parent.getChildAdapterPosition(view) <= 0) {
            return;
        }
        if (parent.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            outRect.right = spacePx;
        } else {
            outRect.left = spacePx;
        }
    }
}
