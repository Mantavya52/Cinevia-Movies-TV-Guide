package com.example.reelgood.ui.details;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.EpisodeDates;
import com.example.reelgood.ui.common.ItemExtras;
import com.example.reelgood.ui.common.StatusAdapter;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.common.ViewAdapter;

import java.util.Collections;
import java.util.List;

/** A season's episodes; tap the circle to mark an episode seen (feeds Watch Next). */
public class EpisodesActivity extends BaseActivity {

    private static final String EXTRA_SEASON = "season";

    private EpisodesViewModel viewModel;
    private EpisodeAdapter adapter;
    private TextView markAll;

    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull MediaItem show, int season) {
        Intent intent = new Intent(context, EpisodesActivity.class).putExtra(EXTRA_SEASON, season);
        ItemExtras.put(intent, show);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MediaItem show = ItemExtras.get(getIntent().getExtras());
        if (show == null) {
            finish();
            return;
        }
        int season = getIntent().getIntExtra(EXTRA_SEASON, 1);
        setContentView(R.layout.activity_episodes);
        applySystemBarPadding(findViewById(R.id.episodes_root));
        new ToolbarController(findViewById(R.id.episodes_toolbar))
                .setTitle(getString(R.string.details_season_name, season))
                .setNavigation(R.drawable.ic_back, R.string.action_back, v -> finish());

        viewModel = new ViewModelProvider(this).get(EpisodesViewModel.class);
        viewModel.init(show, season);

        RecyclerView list = findViewById(R.id.episodes_list);
        // The layout manager goes on first: inflating the header into the list needs it.
        list.setLayoutManager(new LinearLayoutManager(this));
        View header = LayoutInflater.from(this).inflate(R.layout.layout_episodes_header, list, false);
        ((TextView) header.findViewById(R.id.episodes_show)).setText(show.getTitle());
        markAll = header.findViewById(R.id.episodes_mark_all);
        markAll.setOnClickListener(v -> viewModel.setSeasonWatched(
                !viewModel.isSeasonWatched(viewModel.getEntry().getValue())));

        adapter = new EpisodeAdapter(viewModel::setWatched);
        StatusAdapter status = new StatusAdapter(viewModel::load);
        list.setAdapter(new ConcatAdapter(new ViewAdapter(header), adapter, status));

        viewModel.getEpisodes().observe(this, episodes -> {
            adapter.submitList(episodes == null ? Collections.emptyList() : episodes);
            updateMarkAll();
            if (episodes == null) {
                status.show(Boolean.TRUE.equals(viewModel.getFailed().getValue())
                        ? StatusAdapter.State.ERROR : StatusAdapter.State.LOADING,
                        Boolean.TRUE.equals(viewModel.getFailed().getValue())
                                ? getString(R.string.error_load) : null);
            } else {
                status.show(StatusAdapter.State.HIDDEN, null);
            }
        });
        viewModel.getFailed().observe(this, failed -> {
            if (Boolean.TRUE.equals(failed)) {
                status.show(StatusAdapter.State.ERROR, getString(R.string.error_load));
            }
        });
        viewModel.getEntry().observe(this, entry -> {
            adapter.setEntry(entry);
            updateMarkAll();
        });
    }

    private void updateMarkAll() {
        List<EpisodeInfo> episodes = viewModel.getEpisodes().getValue();
        markAll.setVisibility(episodes == null || episodes.isEmpty() ? View.GONE : View.VISIBLE);
        markAll.setText(viewModel.isSeasonWatched(viewModel.getEntry().getValue())
                ? R.string.episodes_unmark_all : R.string.episodes_mark_all);
    }

    /** Episode rows; re-bound when the library's watched set changes. */
    private static final class EpisodeAdapter
            extends ListAdapter<EpisodeInfo, EpisodeAdapter.EpisodeHolder> {

        interface OnToggle {
            void onToggle(@NonNull EpisodeInfo episode, boolean watched);
        }

        private static final DiffUtil.ItemCallback<EpisodeInfo> DIFF =
                new DiffUtil.ItemCallback<EpisodeInfo>() {
                    @Override
                    public boolean areItemsTheSame(@NonNull EpisodeInfo a, @NonNull EpisodeInfo b) {
                        return a.getKey().equals(b.getKey());
                    }

                    @Override
                    public boolean areContentsTheSame(@NonNull EpisodeInfo a,
                                                      @NonNull EpisodeInfo b) {
                        return TextUtils.equals(a.name, b.name)
                                && TextUtils.equals(a.airDate, b.airDate);
                    }
                };

        private final OnToggle onToggle;
        @Nullable
        private LibraryEntry entry;

        EpisodeAdapter(@NonNull OnToggle onToggle) {
            super(DIFF);
            this.onToggle = onToggle;
        }

        @android.annotation.SuppressLint("NotifyDataSetChanged") // Every check may change.
        void setEntry(@Nullable LibraryEntry newEntry) {
            entry = newEntry;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public EpisodeHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new EpisodeHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_episode_row, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull EpisodeHolder holder, int position) {
            EpisodeInfo episode = getItem(position);
            Context context = holder.itemView.getContext();
            boolean watched = entry != null
                    && entry.isEpisodeWatched(episode.season, episode.number);
            holder.title.setText(TextUtils.isEmpty(episode.name)
                    ? context.getString(R.string.episode_title_untitled, episode.number)
                    : context.getString(R.string.episode_title, episode.number, episode.name));
            String date = EpisodeDates.describe(context, episode);
            holder.meta.setText(date);
            holder.meta.setVisibility(date == null ? View.GONE : View.VISIBLE);
            holder.overview.setText(episode.overview);
            holder.overview.setVisibility(TextUtils.isEmpty(episode.overview)
                    ? View.GONE : View.VISIBLE);
            holder.check.setImageResource(watched ? R.drawable.ic_check_circle
                    : R.drawable.ic_circle_outline);
            holder.check.setContentDescription(context.getString(watched
                    ? R.string.cd_episode_seen : R.string.cd_episode_not_seen));
            holder.check.setOnClickListener(v -> onToggle.onToggle(episode, !watched));
        }

        static final class EpisodeHolder extends RecyclerView.ViewHolder {
            final ImageButton check;
            final TextView title;
            final TextView meta;
            final TextView overview;

            EpisodeHolder(@NonNull View itemView) {
                super(itemView);
                check = itemView.findViewById(R.id.episode_check);
                title = itemView.findViewById(R.id.episode_title);
                meta = itemView.findViewById(R.id.episode_meta);
                overview = itemView.findViewById(R.id.episode_overview);
            }
        }
    }
}
