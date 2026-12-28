package com.example.reelgood.ui.watchnext;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.EpisodeCard;
import com.example.reelgood.data.remote.TmdbImages;
import com.example.reelgood.ui.common.EpisodeDates;
import com.example.reelgood.ui.common.Images;
import com.example.reelgood.ui.common.ServiceBadges;

/** Watch Next episode cards ({@code item_episode_card}). */
class EpisodeCardAdapter extends ListAdapter<EpisodeCard, EpisodeCardAdapter.CardHolder> {

    private static final DiffUtil.ItemCallback<EpisodeCard> DIFF =
            new DiffUtil.ItemCallback<EpisodeCard>() {
                @Override
                public boolean areItemsTheSame(@NonNull EpisodeCard a, @NonNull EpisodeCard b) {
                    return a.show.getKey().equals(b.show.getKey());
                }

                @Override
                public boolean areContentsTheSame(@NonNull EpisodeCard a, @NonNull EpisodeCard b) {
                    return a.episode.getKey().equals(b.episode.getKey())
                            && TextUtils.equals(a.episode.name, b.episode.name)
                            && java.util.Objects.equals(a.service, b.service);
                }
            };

    private final Consumer<EpisodeCard> onOpen;
    private final Consumer<EpisodeCard> onMarkSeen;
    private boolean upcoming;

    EpisodeCardAdapter(@NonNull Consumer<EpisodeCard> onOpen,
                       @NonNull Consumer<EpisodeCard> onMarkSeen) {
        super(DIFF);
        this.onOpen = onOpen;
        this.onMarkSeen = onMarkSeen;
    }

    /** Coming Soon cards can't be marked seen yet. */
    @android.annotation.SuppressLint("NotifyDataSetChanged")
    void setUpcoming(boolean comingSoon) {
        if (upcoming != comingSoon) {
            upcoming = comingSoon;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public CardHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CardHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_episode_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CardHolder holder, int position) {
        EpisodeCard card = getItem(position);
        Context context = holder.itemView.getContext();
        holder.show.setText(card.show.getTitle());
        String code = context.getString(R.string.episode_code, card.episode.season,
                card.episode.number);
        holder.episode.setText(TextUtils.isEmpty(card.episode.name) ? code
                : code + " · " + card.episode.name);
        String date = EpisodeDates.describe(context, card.episode);
        holder.date.setText(date);
        holder.date.setVisibility(date == null ? View.GONE : View.VISIBLE);
        if (card.service != null) {
            holder.service.setVisibility(View.VISIBLE);
            ServiceBadges.apply(holder.service, card.service, R.drawable.bg_poster_service_badge);
        } else {
            holder.service.setVisibility(View.GONE);
        }
        Images.load(holder.poster, TmdbImages.poster(card.show.getPosterPath(),
                holder.poster.getLayoutParams().width));
        holder.seen.setVisibility(upcoming ? View.GONE : View.VISIBLE);
        holder.seen.setOnClickListener(v -> onMarkSeen.accept(card));
        holder.itemView.setOnClickListener(v -> onOpen.accept(card));
    }

    @Override
    public void onViewRecycled(@NonNull CardHolder holder) {
        Images.clear(holder.poster);
    }

    static final class CardHolder extends RecyclerView.ViewHolder {
        final ImageView poster;
        final TextView show;
        final TextView episode;
        final TextView date;
        final TextView service;
        final View seen;

        CardHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.episode_card_poster);
            show = itemView.findViewById(R.id.episode_card_show);
            episode = itemView.findViewById(R.id.episode_card_episode);
            date = itemView.findViewById(R.id.episode_card_date);
            service = itemView.findViewById(R.id.episode_card_service);
            seen = itemView.findViewById(R.id.episode_card_seen);
            poster.setClipToOutline(true);
        }
    }
}
