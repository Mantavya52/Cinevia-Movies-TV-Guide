package com.example.reelgood.ui.browse;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.SortOption;
import com.example.reelgood.data.repository.TmdbQueries;
import com.example.reelgood.ui.base.NavActivity;
import com.example.reelgood.ui.common.CollectionAdapter;
import com.example.reelgood.ui.common.DefaultPosterLookup;
import com.example.reelgood.ui.common.EndlessScrollListener;
import com.example.reelgood.ui.common.FilterPanelController;
import com.example.reelgood.ui.common.GridSpacingDecoration;
import com.example.reelgood.ui.common.HorizontalSpaceDecoration;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.PosterAdapter;
import com.example.reelgood.ui.common.PosterMenu;
import com.example.reelgood.ui.common.SortPanelController;
import com.example.reelgood.ui.common.StatusAdapter;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.common.ViewAdapter;

/**
 * A browse list: All Movies / All TV / Recently Added (with genre cards), a genre,
 * a collection, a Discover row's "View All", a service, or All Tracked TV.
 * Sort and Filters open panels in place of their buttons; the grid loads more as you scroll.
 */
public class BrowseActivity extends NavActivity implements PosterAdapter.Listener {

    static final String EXTRA_QUERY = "query";
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_TRACKED = "tracked";

    private BrowseViewModel viewModel;
    private View sortButton;
    private View filtersButton;
    private SortPanelController sortPanel;
    private FilterPanelController filterPanel;

    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull BrowseQuery query,
                                @NonNull String title) {
        return new Intent(context, BrowseActivity.class)
                .putExtra(EXTRA_QUERY, query)
                .putExtra(EXTRA_TITLE, title);
    }

    /** The user's tracked shows ("All Tracked TV"). */
    @NonNull
    public static Intent trackedIntent(@NonNull Context context) {
        return new Intent(context, BrowseActivity.class)
                .putExtra(EXTRA_TRACKED, true)
                .putExtra(EXTRA_TITLE, context.getString(R.string.watch_next_all_tracked));
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        reopen(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse);
        applySystemBarPadding(findViewById(R.id.browse_root));
        setUpBottomNav(findViewById(R.id.browse_bottom_nav));

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        new ToolbarController(findViewById(R.id.browse_toolbar))
                .setTitle(title != null ? title : "")
                .setNavigation(R.drawable.ic_back, R.string.action_back, v -> finish())
                .setAction(R.drawable.ic_group, R.string.cd_search_party,
                        v -> Navigator.searchParty(this));

        viewModel = new ViewModelProvider(this).get(BrowseViewModel.class);

        RecyclerView list = findViewById(R.id.browse_list);
        PosterAdapter posters = new PosterAdapter(DefaultPosterLookup.get(), this, true);
        StatusAdapter status = new StatusAdapter(viewModel::retry);

        // The layout manager goes on first: inflating the header into the list needs it.
        int columns = getResources().getInteger(R.integer.poster_grid_columns);
        GridLayoutManager layoutManager = new GridLayoutManager(this, columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                // Header first, status last: both span the full width.
                boolean poster = position >= 1 && position <= posters.getItemCount();
                return poster ? 1 : columns;
            }
        });
        list.setLayoutManager(layoutManager);

        View header = LayoutInflater.from(this).inflate(R.layout.layout_browse_header, list, false);
        setUpHeader(header);
        ConcatAdapter adapter = new ConcatAdapter(new ViewAdapter(header), posters, status);

        list.addItemDecoration(new GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.screen_margin),
                getResources().getDimensionPixelSize(R.dimen.browse_grid_gap)));
        list.setAdapter(adapter);
        list.addOnScrollListener(new EndlessScrollListener(viewModel::loadMore));

        viewModel.getState().observe(this, state -> {
            posters.submit(state.items);
            if (state.loading) {
                status.show(StatusAdapter.State.LOADING, null);
            } else if (state.failed) {
                status.show(StatusAdapter.State.ERROR, getString(R.string.error_load));
            } else if (state.items.isEmpty()) {
                status.show(StatusAdapter.State.MESSAGE, getString(R.string.empty_filters));
            } else {
                status.show(StatusAdapter.State.HIDDEN, null);
            }
        });
    }

    private void setUpHeader(@NonNull View header) {
        boolean genres = viewModel.showsGenres();
        header.findViewById(R.id.browse_genres_title).setVisibility(genres ? View.VISIBLE : View.GONE);
        RecyclerView genreList = header.findViewById(R.id.browse_genres);
        genreList.setVisibility(genres ? View.VISIBLE : View.GONE);
        if (genres) {
            genreList.setLayoutManager(
                    new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
            genreList.addItemDecoration(new HorizontalSpaceDecoration(
                    getResources().getDimensionPixelSize(R.dimen.collection_card_gap)));
            CollectionAdapter cards = new CollectionAdapter(
                    collection -> Navigator.collection(this, collection));
            cards.submit(TmdbQueries.genresFor(viewModel.getScope()));
            genreList.setItemAnimator(null); // Posters fade in by themselves.
            genreList.setAdapter(cards);
            viewModel.getGenrePosters().observe(this, cards::setPosters);
        }

        sortButton = header.findViewById(R.id.browse_sort);
        filtersButton = header.findViewById(R.id.browse_filters);
        boolean sortable = viewModel.isSortable();

        sortPanel = new SortPanelController(header.findViewById(R.id.browse_sort_panel),
                new SortPanelController.Listener() {
                    @Override
                    public void onSortChosen(@NonNull SortOption option) {
                        viewModel.setSort(option);
                        sortPanel.show(false);
                    }

                    @Override
                    public void onSortPanelShown(boolean shown) {
                        // The open panel takes the place of both buttons.
                        sortButton.setVisibility(shown || !sortable ? View.GONE : View.VISIBLE);
                        filtersButton.setVisibility(shown ? View.GONE : View.VISIBLE);
                        if (shown) {
                            filterPanel.show(false);
                        }
                    }
                });
        sortPanel.select(viewModel.getSort());

        filterPanel = new FilterPanelController(header.findViewById(R.id.browse_filter_panel),
                false, new FilterPanelController.Listener() {
                    @Override
                    public void onFiltersSet(@NonNull FilterState filters,
                                             @Nullable BrowseQuery.Scope scope) {
                        viewModel.setFilters(filters);
                    }

                    @Override
                    public void onFilterPanelShown(boolean shown) {
                        filtersButton.setVisibility(shown ? View.GONE : View.VISIBLE);
                        if (shown) {
                            sortPanel.show(false);
                            filterPanel.bind(viewModel.getFilters(), null);
                        }
                    }
                });

        sortButton.setVisibility(sortable ? View.VISIBLE : View.GONE);
        sortButton.setOnClickListener(v -> sortPanel.show(true));
        filtersButton.setOnClickListener(v -> filterPanel.show(true));
    }

    @Override
    public void onPosterClick(@NonNull MediaItem item) {
        Navigator.details(this, item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull MediaItem item) {
        PosterMenu.show(anchor, item);
    }
}
