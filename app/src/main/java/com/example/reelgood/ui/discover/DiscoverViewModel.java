package com.example.reelgood.ui.discover;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.R;
import com.example.reelgood.data.model.Country;
import com.example.reelgood.data.model.DiscoverRail;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.Person;
import com.example.reelgood.data.model.ServiceShowcase;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.repository.DiscoverRepository;
import com.example.reelgood.data.repository.LoadCallback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the Discover sections, in the same order as the reference app, and loads their
 * content from TMDB. Every section loads on its own: it shows placeholders until its data
 * arrives, and is left out if it comes back empty. If any fail, one error with Retry shows.
 */
public class DiscoverViewModel extends ViewModel {

    private static final String TAG = "DiscoverViewModel";

    private final DiscoverRepository repository;
    private final MutableLiveData<List<DiscoverItem>> items = new MutableLiveData<>();
    private final DiscoverItem.FeaturedCollections collections;

    private DiscoverItem.ServicesHeader header;
    /** Showcase cards with empty poster slots, shown while their titles load. */
    private List<ServiceShowcase> showcasePlaceholders = Collections.emptyList();
    private List<StreamingService> showcaseServices = Collections.emptyList();
    private String region = "";
    /** Bumped on every reload; answers for an older load are dropped. */
    private int generation;
    /** Country / services version the sections were loaded for. */
    private int loadedVersion = -1;

    private final Map<DiscoverRail, Section<MediaItem>> rails = new EnumMap<>(DiscoverRail.class);
    private Section<Person> people = Section.loading();
    private Section<ServiceShowcase> showcases = Section.loading();
    private boolean cleared;

    public DiscoverViewModel() {
        repository = DiscoverRepository.getInstance();
        collections = new DiscoverItem.FeaturedCollections(R.string.discover_featured_collections,
                repository.getFeaturedCollections());
    }

    /**
     * Loads every section for the picked country and services; called with the selection
     * version, so it reloads only when the user changed them.
     */
    public void loadFor(int selectionVersion) {
        if (selectionVersion == loadedVersion) {
            return;
        }
        loadedVersion = selectionVersion;
        generation++;
        List<StreamingService> selectedServices = repository.getSelectedServices();
        Country country = repository.getSelectedCountry();
        header = new DiscoverItem.ServicesHeader(selectedServices, country);

        showcaseServices = repository.getShowcaseServices(selectedServices);
        List<ServiceShowcase> placeholders = new ArrayList<>();
        for (StreamingService service : showcaseServices) {
            placeholders.add(new ServiceShowcase(service, Collections.emptyList()));
        }
        showcasePlaceholders = Collections.unmodifiableList(placeholders);

        region = country.getCode();
        for (DiscoverRail rail : DiscoverRail.values()) {
            loadRail(rail);
        }
        loadPeople();
        loadShowcases();

        publish();
    }

    /** Loads only the sections that failed again, e.g. once the phone is back online. */
    public void retry() {
        for (DiscoverRail rail : DiscoverRail.values()) {
            Section<MediaItem> section = rails.get(rail);
            if (section != null && section.isFailed()) {
                loadRail(rail);
            }
        }
        if (people.isFailed()) {
            loadPeople();
        }
        if (showcases.isFailed()) {
            loadShowcases();
        }
        publish();
    }

    private void loadRail(DiscoverRail rail) {
        rails.put(rail, Section.loading());
        repository.loadRail(rail, region, store(section -> rails.put(rail, section)));
    }

    private void loadPeople() {
        people = Section.loading();
        repository.loadPopularPeople(store(section -> people = section));
    }

    private void loadShowcases() {
        if (showcaseServices.isEmpty()) {
            showcases = Section.loaded(Collections.emptyList());
            return;
        }
        showcases = Section.loading();
        repository.loadServiceShowcases(showcaseServices, region,
                store(section -> showcases = section));
    }

    @NonNull
    public LiveData<List<DiscoverItem>> getItems() {
        return items;
    }

    @Override
    protected void onCleared() {
        cleared = true;
    }

    /** Stores a section's result and republishes the list (ignored once the screen is gone). */
    private <T> LoadCallback<List<T>> store(Consumer<Section<T>> setter) {
        int loadGeneration = generation;
        return new LoadCallback<List<T>>() {
            @Override
            public void onLoaded(@NonNull List<T> result) {
                if (!cleared && loadGeneration == generation) {
                    setter.accept(Section.loaded(result));
                    publish();
                }
            }

            @Override
            public void onFailed(@NonNull Exception error) {
                Log.w(TAG, "A Discover section failed to load", error);
                if (!cleared && loadGeneration == generation) {
                    setter.accept(Section.failed());
                    publish();
                }
            }
        };
    }

    private void publish() {
        List<DiscoverItem> list = new ArrayList<>();

        list.add(header);
        list.add(new DiscoverItem.Link(R.drawable.ic_link_movies, R.string.discover_link_movies));
        list.add(new DiscoverItem.Link(R.drawable.ic_link_tv, R.string.discover_link_tv));
        list.add(new DiscoverItem.Link(R.drawable.ic_link_calendar, R.string.discover_link_recent));

        addRail(list, DiscoverRail.POPULAR_MOVIES);
        addRail(list, DiscoverRail.NEW_TV_SHOWS);
        addRail(list, DiscoverRail.TRENDING_TV_SHOWS);
        addRail(list, DiscoverRail.NEW_MOVIES);

        list.add(new DiscoverItem.Promo(R.drawable.ic_promo_group, R.string.promo_group_title,
                R.string.promo_group_body, R.string.promo_group_button));

        addRail(list, DiscoverRail.POPULAR_TV_SHOWS);
        addRail(list, DiscoverRail.TRENDING_MOVIES);
        addRail(list, DiscoverRail.OSCAR_NOMINEES);
        addRail(list, DiscoverRail.DRAMA);
        addRail(list, DiscoverRail.COMEDY);

        if (people.isLoading()) {
            list.add(new DiscoverItem.People(R.string.discover_popular_people,
                    Collections.emptyList(), true));
        } else if (people.hasItems()) {
            list.add(new DiscoverItem.People(R.string.discover_popular_people, people.data, false));
        } else if (people.isFailed()) {
            addError(list);
        }

        if (showcases.isLoading()) {
            list.add(new DiscoverItem.Showcases(R.string.discover_browse_by_service,
                    showcasePlaceholders, true));
        } else if (showcases.hasItems()) {
            list.add(new DiscoverItem.Showcases(R.string.discover_browse_by_service,
                    showcases.data, false));
        } else if (showcases.isFailed()) {
            addError(list);
        }

        list.add(collections);

        list.add(new DiscoverItem.Promo(R.drawable.ic_promo_roulette, R.string.promo_roulette_title,
                R.string.promo_roulette_body, R.string.promo_roulette_button));

        items.setValue(Collections.unmodifiableList(list));
    }

    private void addRail(List<DiscoverItem> list, DiscoverRail rail) {
        Section<MediaItem> section = rails.get(rail);
        if (section == null) {
            return;
        }
        if (section.isLoading()) {
            list.add(new DiscoverItem.Rail(rail, Collections.emptyList(), true));
        } else if (section.hasItems()) {
            list.add(new DiscoverItem.Rail(rail, section.data, false));
        } else if (section.isFailed()) {
            addError(list);
        }
    }

    /** One error for the whole list, in the place of the first section that failed. */
    private static void addError(List<DiscoverItem> list) {
        for (DiscoverItem item : list) {
            if (item.getType() == DiscoverItem.TYPE_ERROR) {
                return;
            }
        }
        list.add(new DiscoverItem.LoadError());
    }

    /** Load state of one section's list. */
    private static final class Section<T> {

        private enum State { LOADING, LOADED, FAILED }

        private final State state;
        /** Kept as the same list object until the section reloads (see DiscoverItem). */
        final List<T> data;

        private Section(State state, List<T> data) {
            this.state = state;
            this.data = data;
        }

        static <T> Section<T> loading() {
            return new Section<>(State.LOADING, Collections.emptyList());
        }

        static <T> Section<T> loaded(List<T> data) {
            return new Section<>(State.LOADED, Collections.unmodifiableList(data));
        }

        static <T> Section<T> failed() {
            return new Section<>(State.FAILED, Collections.emptyList());
        }

        boolean isLoading() {
            return state == State.LOADING;
        }

        boolean isFailed() {
            return state == State.FAILED;
        }

        boolean hasItems() {
            return state == State.LOADED && !data.isEmpty();
        }
    }
}
