package com.example.reelgood.ui.watchnext;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.EpisodeCard;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.remote.TmdbImages;
import com.example.reelgood.ui.common.DefaultPosterLookup;
import com.example.reelgood.ui.common.GridSpacingDecoration;
import com.example.reelgood.ui.common.Images;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.PosterAdapter;
import com.example.reelgood.ui.common.PosterMenu;
import com.example.reelgood.ui.common.StatusAdapter;
import com.example.reelgood.ui.common.SubTabsController;
import com.example.reelgood.ui.common.TabBarController;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.common.ViewAdapter;

import java.util.Collections;
import java.util.List;

/**
 * Watch Next tab. TV: All Tracked TV, then next episodes to watch (Continue Watching) or
 * upcoming ones (Coming Soon). Movies: To See and Seen It grids.
 */
public class WatchNextFragment extends Fragment implements PosterAdapter.Listener {

    private static final int TAB_TV = 0;
    /** Wide TMDB pictures for the empty lists: Rick and Morty, and Stranger Things. */
    private static final String ART_CONTINUE = "/iFOkrSrJRwE27PwbyQeYLlMJXzw.jpg";
    private static final String ART_COMING_SOON = "/9P4IIMYY3HifqeruZq0ZZ9g7YUi.jpg";

    private WatchNextViewModel viewModel;
    private RecyclerView tvList;
    private RecyclerView movieList;

    private EpisodeCardAdapter cards;
    private StatusAdapter episodeStatus;
    private ViewAdapter tvEmpty;
    private TextView tvEmptyText;
    private ImageView tvEmptyArt;
    private TextView tvEmptyCaption;
    private SubTabsController episodeTabs;

    private PosterAdapter movies;
    private ViewAdapter movieEmpty;
    private TextView movieEmptyText;
    private SubTabsController movieTabs;

    public WatchNextFragment() {
        super(R.layout.fragment_watch_next);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(WatchNextViewModel.class);
        new ToolbarController(view.findViewById(R.id.watch_next_toolbar))
                .setTitle(R.string.nav_watch_next);

        tvList = view.findViewById(R.id.watch_next_tv);
        movieList = view.findViewById(R.id.watch_next_movies);
        TabBarController tabs = new TabBarController(view.findViewById(R.id.watch_next_tabs),
                R.string.watch_next_tab_tv, R.string.watch_next_tab_movies, this::showTab);
        tabs.select(TAB_TV, false);

        setUpTv();
        setUpMovies();
        showTab(TAB_TV);

        viewModel.getEpisodes().observe(getViewLifecycleOwner(), state -> renderEpisodes());
        viewModel.getToSee().observe(getViewLifecycleOwner(), items -> renderMovies());
        viewModel.getSeen().observe(getViewLifecycleOwner(), items -> renderMovies());
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && viewModel != null) {
            viewModel.refresh();
        }
    }

    private void showTab(int index) {
        tvList.setVisibility(index == TAB_TV ? View.VISIBLE : View.GONE);
        movieList.setVisibility(index == TAB_TV ? View.GONE : View.VISIBLE);
    }

    private void setUpTv() {
        // The layout manager goes on first: inflating rows into the list needs it.
        tvList.setLayoutManager(new LinearLayoutManager(requireContext()));
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View header = inflater.inflate(R.layout.layout_watch_next_tv_header, tvList, false);
        header.findViewById(R.id.watch_next_all_tracked)
                .setOnClickListener(v -> Navigator.trackedTv(requireContext()));
        episodeTabs = new SubTabsController(header.findViewById(R.id.watch_next_episode_tabs),
                R.string.watch_next_continue, R.string.watch_next_coming_soon,
                index -> renderEpisodes());
        episodeTabs.select(0);

        View empty = inflater.inflate(R.layout.layout_watch_next_empty, tvList, false);
        tvEmptyText = empty.findViewById(R.id.empty_text);
        tvEmptyArt = empty.findViewById(R.id.art_poster);
        tvEmptyArt.setClipToOutline(true);
        tvEmptyArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        tvEmptyCaption = empty.findViewById(R.id.art_caption);
        tvEmpty = new ViewAdapter(empty);

        cards = new EpisodeCardAdapter(card -> Navigator.details(requireContext(), card.show),
                viewModel::markSeen);
        episodeStatus = new StatusAdapter(viewModel::retry);
        tvList.setAdapter(new ConcatAdapter(new ViewAdapter(header), cards, episodeStatus,
                tvEmpty));
    }

    private void setUpMovies() {
        movies = new PosterAdapter(DefaultPosterLookup.get(), this, true);
        // The layout manager goes on first: inflating rows into the list needs it.
        int columns = getResources().getInteger(R.integer.poster_grid_columns);
        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                boolean poster = position >= 1 && position <= movies.getItemCount();
                return poster ? 1 : columns;
            }
        });
        movieList.setLayoutManager(layoutManager);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View header = inflater.inflate(R.layout.layout_watch_next_movies_header, movieList, false);
        movieTabs = new SubTabsController(header.findViewById(R.id.watch_next_movie_tabs),
                R.string.watch_next_to_see, R.string.watch_next_seen, index -> renderMovies());
        movieTabs.select(0);

        View empty = inflater.inflate(R.layout.layout_watch_next_empty, movieList, false);
        empty.findViewById(R.id.empty_art).setVisibility(View.GONE);
        movieEmptyText = empty.findViewById(R.id.empty_text);
        movieEmpty = new ViewAdapter(empty);

        movieList.addItemDecoration(new GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.screen_margin),
                getResources().getDimensionPixelSize(R.dimen.browse_grid_gap)));
        movieList.setAdapter(new ConcatAdapter(new ViewAdapter(header), movies, movieEmpty));
    }

    private void renderEpisodes() {
        WatchNextViewModel.EpisodesState state = viewModel.getEpisodes().getValue();
        if (state == null) {
            return;
        }
        boolean comingSoon = episodeTabs.getSelected() == 1;
        List<EpisodeCard> list = comingSoon ? state.comingSoon : state.continueWatching;
        cards.setUpcoming(comingSoon);
        cards.submitList(list);

        if (state.loading && list.isEmpty()) {
            episodeStatus.show(StatusAdapter.State.LOADING, null);
        } else if (state.failed && list.isEmpty()) {
            episodeStatus.show(StatusAdapter.State.ERROR, getString(R.string.error_load));
        } else {
            episodeStatus.show(StatusAdapter.State.HIDDEN, null);
        }
        boolean empty = list.isEmpty() && !state.loading && !state.failed;
        tvEmpty.setVisible(empty);
        tvEmptyText.setText(comingSoon ? R.string.watch_next_empty_soon
                : R.string.watch_next_empty_tv);
        if (empty) {
            tvEmptyCaption.setText(comingSoon ? R.string.art_track_show_soon
                    : R.string.art_track_show);
            Images.load(tvEmptyArt, TmdbImages.backdrop(
                    comingSoon ? ART_COMING_SOON : ART_CONTINUE,
                    getResources().getDimensionPixelSize(R.dimen.art_track_poster_width)));
        }
    }

    private void renderMovies() {
        boolean seenTab = movieTabs.getSelected() == 1;
        List<MediaItem> list = seenTab ? viewModel.getSeen().getValue()
                : viewModel.getToSee().getValue();
        if (list == null) {
            list = Collections.emptyList();
        }
        movies.submit(list);
        movieEmpty.setVisible(list.isEmpty());
        movieEmptyText.setText(seenTab ? R.string.watch_next_empty_seen
                : R.string.watch_next_empty_to_see);
    }

    @Override
    public void onPosterClick(@NonNull MediaItem item) {
        Navigator.details(requireContext(), item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull MediaItem item) {
        PosterMenu.show(anchor, item);
    }
}
