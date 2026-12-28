package com.example.reelgood.ui.common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.remote.TmdbImages;

import java.util.ArrayList;
import java.util.List;

/**
 * Poster cards: fixed-width cards in horizontal rows ({@code item_poster_card}) or cards that
 * fill a grid column ({@code item_poster_grid}). Shows grey placeholder cards while loading.
 * Shows the TMDB user rating; the service badge is looked up once a card is shown.
 */
public class PosterAdapter extends RecyclerView.Adapter<PosterAdapter.PosterViewHolder> {

    /** Taps on a card and on its "more" button. */
    public interface Listener {
        void onPosterClick(@NonNull MediaItem item);

        void onPosterMenu(@NonNull View anchor, @NonNull MediaItem item);
    }

    @Nullable
    private final PosterLookup lookup;
    @Nullable
    private final Listener listener;
    private final boolean grid;
    private final List<MediaItem> items = new ArrayList<>();
    private int placeholderCount;

    /** Horizontal row cards. */
    public PosterAdapter(@Nullable PosterLookup lookup, @Nullable Listener listener) {
        this(lookup, listener, false);
    }

    /**
     * @param lookup finds badges and ratings; null shows neither
     * @param grid   true for cards that fill a grid column
     */
    public PosterAdapter(@Nullable PosterLookup lookup, @Nullable Listener listener,
                         boolean grid) {
        this.lookup = lookup;
        this.listener = listener;
        this.grid = grid;
    }

    /**
     * Shows {@code newItems}. When the new list only adds titles after the current ones
     * (the next page), just the new cards are inserted.
     */
    @SuppressLint("NotifyDataSetChanged")
    public void submit(@NonNull List<MediaItem> newItems) {
        int oldSize = items.size();
        boolean appended = placeholderCount == 0 && oldSize > 0 && newItems.size() > oldSize
                && startsWith(newItems, items);
        items.clear();
        items.addAll(newItems);
        placeholderCount = 0;
        if (appended) {
            notifyItemRangeInserted(oldSize, newItems.size() - oldSize);
        } else {
            notifyDataSetChanged();
        }
    }

    /** Empty grey cards while the row loads. */
    @SuppressLint("NotifyDataSetChanged")
    public void showPlaceholders(int count) {
        items.clear();
        placeholderCount = count;
        notifyDataSetChanged();
    }

    private static boolean startsWith(List<MediaItem> list, List<MediaItem> prefix) {
        for (int i = 0; i < prefix.size(); i++) {
            if (list.get(i) != prefix.get(i)) {
                return false;
            }
        }
        return true;
    }

    @NonNull
    @Override
    public PosterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                grid ? R.layout.item_poster_grid : R.layout.item_poster_card, parent, false);
        return new PosterViewHolder(view, grid);
    }

    @Override
    public void onBindViewHolder(@NonNull PosterViewHolder holder, int position) {
        if (items.isEmpty()) {
            holder.bindPlaceholder();
        } else {
            holder.bind(items.get(position), lookup, listener);
        }
    }

    @Override
    public void onViewRecycled(@NonNull PosterViewHolder holder) {
        holder.clearImage();
    }

    @Override
    public int getItemCount() {
        return items.isEmpty() ? placeholderCount : items.size();
    }

    public static final class PosterViewHolder extends RecyclerView.ViewHolder {

        private final ImageView poster;
        private final TextView tvBadge;
        private final TextView serviceBadge;
        private final TextView title;
        private final View scores;
        private final TextView rating;
        private final View menu;
        private final int posterWidthPx;
        /** Title this card shows now; a badge or rating for another title is dropped. */
        @Nullable
        private String boundKey;

        PosterViewHolder(@NonNull View itemView, boolean grid) {
            super(itemView);
            poster = itemView.findViewById(R.id.poster_image);
            tvBadge = itemView.findViewById(R.id.poster_tv_badge);
            serviceBadge = itemView.findViewById(R.id.poster_service_badge);
            title = itemView.findViewById(R.id.poster_title);
            scores = itemView.findViewById(R.id.poster_scores);
            rating = itemView.findViewById(R.id.poster_rating);
            menu = itemView.findViewById(R.id.poster_menu);
            if (grid) {
                int columns = itemView.getResources().getInteger(R.integer.poster_grid_columns);
                posterWidthPx = itemView.getResources().getDisplayMetrics().widthPixels / columns;
            } else {
                posterWidthPx = itemView.getResources()
                        .getDimensionPixelSize(R.dimen.poster_card_width);
            }
            // Clip the poster and the info strip to the card's rounded corners.
            itemView.setClipToOutline(true);
        }

        void bind(@NonNull MediaItem item, @Nullable PosterLookup lookup,
                  @Nullable Listener listener) {
            Context context = itemView.getContext();
            String key = item.getKey();
            boundKey = key;

            title.setText(item.getTitle());
            scores.setVisibility(View.VISIBLE);
            menu.setVisibility(View.VISIBLE);
            tvBadge.setVisibility(item.isTvShow() ? View.VISIBLE : View.GONE);
            Images.load(poster, TmdbImages.poster(item.getPosterPath(), posterWidthPx));

            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onPosterClick(item));
                menu.setOnClickListener(v -> listener.onPosterMenu(menu, item));
            } else {
                itemView.setOnClickListener(null);
                menu.setOnClickListener(null);
            }

            serviceBadge.setVisibility(View.GONE);
            if (lookup != null) {
                lookup.findService(item, service -> {
                    if (key.equals(boundKey)) {
                        serviceBadge.setVisibility(View.VISIBLE);
                        ServiceBadges.apply(serviceBadge, service, R.drawable.bg_poster_service_badge);
                    }
                });
            }

            String value = Ratings.of(item.getScore());
            if (value == null) {
                rating.setText(R.string.poster_no_rating);
                itemView.setContentDescription(item.getTitle());
            } else {
                rating.setText(value);
                itemView.setContentDescription(
                        context.getString(R.string.cd_poster, item.getTitle(), value));
            }
        }

        void bindPlaceholder() {
            boundKey = null;
            clearImage();
            title.setText(null);
            scores.setVisibility(View.INVISIBLE);
            menu.setVisibility(View.INVISIBLE);
            tvBadge.setVisibility(View.GONE);
            serviceBadge.setVisibility(View.GONE);
            itemView.setOnClickListener(null);
            itemView.setContentDescription(null);
        }

        void clearImage() {
            Images.clear(poster);
        }
    }
}
