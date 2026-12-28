package com.example.reelgood.ui.common;

import android.annotation.SuppressLint;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Shows one ready-made view as a list item (a screen's header or empty state inside a
 * ConcatAdapter). The view keeps its own state, so it is never recycled into another item.
 */
public final class ViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final View view;
    private boolean visible = true;

    /** @param view inflated with the RecyclerView as parent (not attached) */
    public ViewAdapter(@NonNull View view) {
        this.view = view;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setVisible(boolean show) {
        if (show == visible) {
            return;
        }
        visible = show;
        if (show) {
            notifyItemInserted(0);
        } else {
            notifyItemRemoved(0);
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (view.getParent() instanceof ViewGroup) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
        RecyclerView.ViewHolder holder = new RecyclerView.ViewHolder(view) {
        };
        holder.setIsRecyclable(false);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        // The view is configured directly by its screen.
    }

    @Override
    public int getItemCount() {
        return visible ? 1 : 0;
    }
}
