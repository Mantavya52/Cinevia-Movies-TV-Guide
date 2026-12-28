package com.example.reelgood.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;

/** List footer ({@code item_status}): a spinner, a message, or an error with Retry. */
public final class StatusAdapter extends RecyclerView.Adapter<StatusAdapter.StatusViewHolder> {

    public enum State { HIDDEN, LOADING, MESSAGE, ERROR }

    @Nullable
    private final Runnable onRetry;
    private State state = State.HIDDEN;
    @Nullable
    private CharSequence message;

    public StatusAdapter(@Nullable Runnable onRetry) {
        this.onRetry = onRetry;
    }

    public void show(@NonNull State newState, @Nullable CharSequence newMessage) {
        boolean wasShown = state != State.HIDDEN;
        boolean shown = newState != State.HIDDEN;
        boolean same = newState == state && android.text.TextUtils.equals(newMessage, message);
        state = newState;
        message = newMessage;
        if (wasShown && !shown) {
            notifyItemRemoved(0);
        } else if (!wasShown && shown) {
            notifyItemInserted(0);
        } else if (shown && !same) {
            notifyItemChanged(0);
        }
    }

    public boolean isShown() {
        return state != State.HIDDEN;
    }

    @NonNull
    @Override
    public StatusViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_status, parent, false);
        return new StatusViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatusViewHolder holder, int position) {
        holder.progress.setVisibility(state == State.LOADING ? View.VISIBLE : View.GONE);
        holder.message.setVisibility(message != null && state != State.LOADING
                ? View.VISIBLE : View.GONE);
        holder.message.setText(message);
        holder.retry.setVisibility(state == State.ERROR && onRetry != null
                ? View.VISIBLE : View.GONE);
        holder.retry.setOnClickListener(v -> {
            if (onRetry != null) {
                onRetry.run();
            }
        });
    }

    @Override
    public int getItemCount() {
        return state == State.HIDDEN ? 0 : 1;
    }

    static final class StatusViewHolder extends RecyclerView.ViewHolder {
        final View progress;
        final TextView message;
        final View retry;

        StatusViewHolder(@NonNull View itemView) {
            super(itemView);
            progress = itemView.findViewById(R.id.status_progress);
            message = itemView.findViewById(R.id.status_message);
            retry = itemView.findViewById(R.id.status_retry);
        }
    }
}
