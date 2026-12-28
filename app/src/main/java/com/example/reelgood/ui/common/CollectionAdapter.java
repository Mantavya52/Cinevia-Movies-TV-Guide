package com.example.reelgood.ui.common;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.MediaCollection;

import java.util.ArrayList;
import java.util.List;

/** Genre and "Featured Collections" cards, tinted with each card's colour. */
public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.CollectionViewHolder> {

    @Nullable
    private final Consumer<MediaCollection> onClick;
    private final List<MediaCollection> collections = new ArrayList<>();

    public CollectionAdapter(@Nullable Consumer<MediaCollection> onClick) {
        this.onClick = onClick;
    }

    @SuppressLint("NotifyDataSetChanged") // Whole list is swapped when the row is re-bound.
    public void submit(@NonNull List<MediaCollection> newCollections) {
        collections.clear();
        collections.addAll(newCollections);
        notifyDataSetChanged();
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
        holder.title.setText(collection.getName());
        ViewCompat.setBackgroundTintList(holder.itemView,
                ColorStateList.valueOf(collection.getTint()));
        holder.itemView.setOnClickListener(onClick == null ? null
                : v -> onClick.accept(collection));
    }

    @Override
    public int getItemCount() {
        return collections.size();
    }

    static final class CollectionViewHolder extends RecyclerView.ViewHolder {
        final TextView title;

        CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.collection_title);
        }
    }
}
