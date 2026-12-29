package com.example.reelgood.ui.common;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.util.Consumer;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.remote.TmdbImages;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Genre and "Featured Collections" cards, tinted with each card's colour or showing a poster. */
public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.CollectionViewHolder> {

    @Nullable
    private final Consumer<MediaCollection> onClick;
    private final List<MediaCollection> collections = new ArrayList<>();
    /** Poster paths by collection id; cards without one keep their colour. */
    private final Map<String, String> posters = new HashMap<>();

    public CollectionAdapter(@Nullable Consumer<MediaCollection> onClick) {
        this.onClick = onClick;
    }

    @SuppressLint("NotifyDataSetChanged") // Whole list is swapped when the row is re-bound.
    public void submit(@NonNull List<MediaCollection> newCollections) {
        collections.clear();
        collections.addAll(newCollections);
        notifyDataSetChanged();
    }

    /** Adds posters as they arrive; only the cards that changed are redrawn. */
    public void setPosters(@NonNull Map<String, String> newPosters) {
        for (int i = 0; i < collections.size(); i++) {
            String id = collections.get(i).getId();
            String path = newPosters.get(id);
            if (path != null && !Objects.equals(path, posters.put(id, path))) {
                notifyItemChanged(i);
            }
        }
    }

    @NonNull
    @Override
    public CollectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_collection_card, parent, false);
        return new CollectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CollectionViewHolder holder, int position) {
        MediaCollection collection = collections.get(position);
        holder.title.setText(Labels.of(holder.itemView.getContext(), collection.getName()));
        String poster = posters.get(collection.getId());
        // A poster sits on a dark card instead of the colour, so the title stays readable.
        ViewCompat.setBackgroundTintList(holder.itemView, ColorStateList.valueOf(poster == null
                ? collection.getTint()
                : ContextCompat.getColor(holder.itemView.getContext(), R.color.rg_background)));
        holder.itemView.setForeground(poster == null ? holder.split : null);
        holder.poster.setVisibility(poster == null ? View.GONE : View.VISIBLE);
        Images.load(holder.poster, TmdbImages.poster(poster, holder.itemView.getResources()
                .getDimensionPixelSize(R.dimen.collection_card_width)));
        holder.itemView.setOnClickListener(onClick == null ? null
                : v -> onClick.accept(collection));
    }

    @Override
    public int getItemCount() {
        return collections.size();
    }

    static final class CollectionViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final ImageView poster;
        @Nullable
        final Drawable split;

        CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.collection_title);
            poster = itemView.findViewById(R.id.collection_poster);
            split = itemView.getForeground();
            itemView.setClipToOutline(true);
        }
    }
}
