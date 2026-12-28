package com.example.reelgood.ui.discover;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.example.reelgood.R;
import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.DiscoverRail;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.Person;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.data.repository.TmdbQueries;
import com.example.reelgood.ui.common.DefaultPosterLookup;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.PosterMenu;

/**
 * Discover tab: pinned search bar and a vertical list of sections
 * (services, browse links, poster rows, Search Party, actors, services, collections, Roulette).
 * Content comes from TMDB and reloads when the user changes their country or services.
 */
public class DiscoverFragment extends Fragment implements DiscoverActions {

    private DiscoverViewModel viewModel;

    public DiscoverFragment() {
        super(R.layout.fragment_discover);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DiscoverViewModel.class);

        view.findViewById(R.id.discover_search_bar)
                .setOnClickListener(v -> Navigator.search(requireContext()));

        RecyclerView list = view.findViewById(R.id.discover_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        // Rows are re-bound in place when their data arrives. The default cross-fade
        // would build a second copy of each row (and its inner list) instead.
        RecyclerView.ItemAnimator animator = list.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
        }
        DiscoverAdapter adapter = new DiscoverAdapter(DefaultPosterLookup.get(), this);
        list.setAdapter(adapter);

        viewModel.getItems().observe(getViewLifecycleOwner(), adapter::submitList);
        SelectionRepository.getInstance().getVersion()
                .observe(getViewLifecycleOwner(), viewModel::loadFor);
    }

    private String region() {
        return SelectionRepository.getInstance().getRegion();
    }

    @Override
    public void onPosterClick(@NonNull MediaItem item) {
        Navigator.details(requireContext(), item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull MediaItem item) {
        PosterMenu.show(anchor, item);
    }

    @Override
    public void onEditServices() {
        Navigator.editServices(requireContext());
    }

    @Override
    public void onEditCountry() {
        Navigator.editCountry(requireContext());
    }

    @Override
    public void onLink(@StringRes int titleRes) {
        if (titleRes == R.string.discover_link_movies) {
            Navigator.browse(requireContext(), TmdbQueries.allMovies(region()),
                    getString(R.string.browse_title_movies));
        } else if (titleRes == R.string.discover_link_tv) {
            Navigator.browse(requireContext(), TmdbQueries.allTv(region()),
                    getString(R.string.browse_title_tv));
        } else {
            Navigator.browse(requireContext(), TmdbQueries.recentlyAdded(region()),
                    getString(R.string.browse_title_recent));
        }
    }

    @Override
    public void onViewAll(@NonNull DiscoverRail rail) {
        Navigator.browse(requireContext(), TmdbQueries.rail(rail, region()),
                getString(rail.getTitleRes()));
    }

    @Override
    public void onPerson(@NonNull Person person) {
        Navigator.person(requireContext(), person.getTmdbId(), person.getName());
    }

    @Override
    public void onService(@NonNull StreamingService service) {
        BrowseQuery query = TmdbQueries.service(service, region());
        if (query == null) {
            return;
        }
        Navigator.browse(requireContext(), query,
                service.isFreeBundle() ? getString(R.string.showcase_title_free)
                        : getString(R.string.showcase_title_service, service.getName()));
    }

    @Override
    public void onCollection(@NonNull MediaCollection collection) {
        Navigator.collection(requireContext(), collection);
    }

    @Override
    public void onPromo(@StringRes int titleRes, @NonNull View button) {
        if (titleRes == R.string.promo_group_title) {
            Navigator.searchParty(requireContext());
        } else {
            Navigator.roulette(requireContext());
        }
    }

    @Override
    public void onRetry() {
        viewModel.retry();
    }
}
