package com.example.reelgood.ui.discover;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.ServiceShowcase;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.TmdbImages;
import com.example.reelgood.ui.common.Images;
import com.example.reelgood.ui.common.ServiceBadges;
import com.example.reelgood.ui.common.PosterLookup;

import java.util.ArrayList;
import java.util.List;

/**
 * "Browse by Service" cards: service badge, headline and the service's first two posters.
 * A showcase with no titles yet is still loading, so its poster slots stay grey.
 */
class ShowcaseAdapter extends RecyclerView.Adapter<ShowcaseAdapter.ShowcaseViewHolder> {

    private static final int SLOTS = 2;

    @Nullable
    private final PosterLookup lookup;
    private final Consumer<StreamingService> onService;
    private final Consumer<MediaItem> onPoster;
    private final List<ServiceShowcase> showcases = new ArrayList<>();

    ShowcaseAdapter(@Nullable PosterLookup lookup, @NonNull Consumer<StreamingService> onService,
                    @NonNull Consumer<MediaItem> onPoster) {
        this.lookup = lookup;
        this.onService = onService;
        this.onPoster = onPoster;
    }

    @SuppressLint("NotifyDataSetChanged") // Whole list is swapped when the row is re-bound.
    void submit(@NonNull List<ServiceShowcase> newShowcases) {
        showcases.clear();
        showcases.addAll(newShowcases);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShowcaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_showcase, parent, false);
        return new ShowcaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShowcaseViewHolder holder, int position) {
        holder.bind(showcases.get(position), lookup, onService, onPoster);
    }

    @Override
    public void onViewRecycled(@NonNull ShowcaseViewHolder holder) {
        holder.clearImages();
    }

    @Override
    public int getItemCount() {
        return showcases.size();
    }

    static final class ShowcaseViewHolder extends RecyclerView.ViewHolder {
        private final TextView logo;
        private final TextView title;
        private final View[] posters = new View[SLOTS];
        private final ImageView[] images = new ImageView[SLOTS];
        private final TextView[] badges = new TextView[SLOTS];
        /** Title each slot shows now; a badge that arrives for another title is dropped. */
        private final String[] boundKeys = new String[SLOTS];
        private final int posterWidthPx;

        ShowcaseViewHolder(@NonNull View itemView) {
            super(itemView);
            logo = itemView.findViewById(R.id.showcase_logo);
            title = itemView.findViewById(R.id.showcase_title);
            posters[0] = itemView.findViewById(R.id.showcase_poster_start);
            posters[1] = itemView.findViewById(R.id.showcase_poster_end);
            images[0] = itemView.findViewById(R.id.showcase_image_start);
            images[1] = itemView.findViewById(R.id.showcase_image_end);
            badges[0] = itemView.findViewById(R.id.showcase_badge_start);
            badges[1] = itemView.findViewById(R.id.showcase_badge_end);
            posterWidthPx = itemView.getResources()
                    .getDimensionPixelSize(R.dimen.showcase_poster_width);
            for (View poster : posters) {
                poster.setClipToOutline(true);
            }
        }

        void bind(@NonNull ServiceShowcase showcase, @Nullable PosterLookup lookup,
                  @NonNull Consumer<StreamingService> onService,
                  @NonNull Consumer<MediaItem> onPoster) {
            Context context = itemView.getContext();
            StreamingService service = showcase.getService();
            ServiceBadges.apply(logo, service, R.drawable.bg_logo_badge);
            itemView.setOnClickListener(v -> onService.accept(service));
            title.setText(service.isFreeBundle()
                    ? context.getString(R.string.showcase_title_free)
                    : context.getString(R.string.showcase_title_service, service.getName()));

            List<MediaItem> items = showcase.getItems();
            boolean loading = items.isEmpty();
            for (int i = 0; i < SLOTS; i++) {
                badges[i].setVisibility(View.GONE);
                boundKeys[i] = null;
                if (loading || i >= items.size()) {
                    Images.clear(images[i]);
                    posters[i].setContentDescription(null);
                    posters[i].setOnClickListener(null);
                    // A loading slot stays grey; a missing one keeps its space so cards match.
                    posters[i].setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
                    continue;
                }
                MediaItem item = items.get(i);
                String key = item.getKey();
                boundKeys[i] = key;
                posters[i].setVisibility(View.VISIBLE);
                posters[i].setContentDescription(item.getTitle());
                posters[i].setOnClickListener(v -> onPoster.accept(item));
                Images.load(images[i], TmdbImages.poster(item.getPosterPath(), posterWidthPx));
                if (lookup != null) {
                    int slot = i;
                    lookup.findService(item, found -> {
                        if (key.equals(boundKeys[slot])) {
                            badges[slot].setVisibility(View.VISIBLE);
                            ServiceBadges.apply(badges[slot], found,
                                    R.drawable.bg_poster_service_badge);
                        }
                    });
                }
            }
        }

        void clearImages() {
            for (ImageView image : images) {
                Images.clear(image);
            }
        }
    }
}
