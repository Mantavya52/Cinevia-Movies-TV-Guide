package com.example.reelgood.data.repository;

import android.graphics.Color;

import androidx.annotation.NonNull;

import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.Country;
import com.example.reelgood.data.model.DiscoverRail;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.Person;
import com.example.reelgood.data.model.ServiceShowcase;
import com.example.reelgood.data.model.SortOption;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.TmdbProviders;
import com.example.reelgood.data.remote.dto.TmdbMedia;
import com.example.reelgood.data.remote.dto.TmdbPage;
import com.example.reelgood.data.remote.dto.TmdbPerson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Content for the Discover screen.
 * Poster rows, popular people and "Browse by Service" come from TMDB (through the Worker),
 * for the country and services the user picked. Featured Collections are the app's own list.
 * Loads run on a small background pool and report back on the main thread.
 */
public final class DiscoverRepository {

    private static final int ROW_SIZE = 20;
    private static final int SHOWCASE_SIZE = 10;
    /** TMDB's popular people list is noisy: keep people known for a title with this many votes. */
    private static final int MIN_KNOWN_FOR_VOTES = 1000;

    private static DiscoverRepository instance;

    private final SelectionRepository selection;
    private final BrowseRepository browse;
    private final TmdbApiService api;

    private DiscoverRepository() {
        selection = SelectionRepository.getInstance();
        browse = BrowseRepository.getInstance();
        api = RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized DiscoverRepository getInstance() {
        if (instance == null) {
            instance = new DiscoverRepository();
        }
        return instance;
    }

    // region Local data

    /** Badges under "Browse Your Services": the services the user picked. */
    @NonNull
    public List<StreamingService> getSelectedServices() {
        return selection.getServices();
    }

    /** Country whose flag is shown on Discover and whose offers are listed. */
    @NonNull
    public Country getSelectedCountry() {
        return selection.getCountry();
    }

    /** The services "Browse by Service" can find titles for, out of {@code picked}. */
    @NonNull
    public List<StreamingService> getShowcaseServices(@NonNull List<StreamingService> picked) {
        List<StreamingService> list = new ArrayList<>();
        for (StreamingService service : picked) {
            if (service.isFreeBundle() || !TmdbProviders.providerIds(service.getName()).isEmpty()) {
                list.add(service);
            }
        }
        return Collections.unmodifiableList(list);
    }

    /** The app's own curated collections (not TMDB "collections", which are film series). */
    @NonNull
    public List<MediaCollection> getFeaturedCollections() {
        return Arrays.asList(
                collection("Best Sci-Fi", "#B9636B"),
                collection("Female Directors", "#C27A2E"),
                collection("1980s Movies", "#8E8A4E"),
                collection("Award Winners", "#5E6FB0"));
    }

    // endregion

    // region TMDB loads

    public void loadRail(@NonNull DiscoverRail rail, @NonNull String region,
                         @NonNull LoadCallback<List<MediaItem>> callback) {
        TmdbTasks.run(() -> fetchRail(rail, region), callback);
    }

    public void loadPopularPeople(@NonNull LoadCallback<List<Person>> callback) {
        TmdbTasks.run(this::fetchPopularPeople, callback);
    }

    /** One showcase per service that has titles; services without any are left out. */
    public void loadServiceShowcases(@NonNull List<StreamingService> showcaseServices,
                                     @NonNull String region,
                                     @NonNull LoadCallback<List<ServiceShowcase>> callback) {
        TmdbTasks.run(() -> fetchShowcases(showcaseServices, region), callback);
    }

    /** A row is the first page of its "View All" list. */
    private List<MediaItem> fetchRail(DiscoverRail rail, String region) throws IOException {
        BrowseQuery query = TmdbQueries.rail(rail, region);
        List<MediaItem> items = browse.fetchPage(query, SortOption.DEFAULT, FilterState.any(), 1)
                .items;
        return items.size() > ROW_SIZE ? new ArrayList<>(items.subList(0, ROW_SIZE)) : items;
    }

    private List<Person> fetchPopularPeople() throws IOException {
        TmdbPage<TmdbPerson> page = TmdbTasks.execute(api.popularPeople());
        List<Person> people = new ArrayList<>();
        for (TmdbPerson person : page.getResults()) {
            String name = person.getName();
            if (name != null && isWellKnown(person)) {
                people.add(new Person(person.getId(), name, person.getProfilePath()));
            }
        }
        return people;
    }

    /** Actors and directors with a photo who are known for a widely rated title. */
    private static boolean isWellKnown(TmdbPerson person) {
        String department = person.getKnownForDepartment();
        if (person.getProfilePath() == null
                || !("Acting".equals(department) || "Directing".equals(department))) {
            return false;
        }
        for (TmdbMedia media : person.getKnownFor()) {
            if (media.getVoteCount() >= MIN_KNOWN_FOR_VOTES) {
                return true;
            }
        }
        return false;
    }

    private List<ServiceShowcase> fetchShowcases(List<StreamingService> showcaseServices,
                                                 String region) throws IOException {
        List<ServiceShowcase> list = new ArrayList<>();
        IOException lastError = null;
        for (StreamingService service : showcaseServices) {
            BrowseQuery query = TmdbQueries.service(service, region);
            if (query == null) {
                continue;
            }
            try {
                List<MediaItem> items = browse.fetchPage(query, SortOption.DEFAULT,
                        FilterState.any(), 1).items;
                if (!items.isEmpty()) {
                    list.add(new ServiceShowcase(service, items.size() > SHOWCASE_SIZE
                            ? new ArrayList<>(items.subList(0, SHOWCASE_SIZE)) : items));
                }
            } catch (IOException e) {
                lastError = e;
            }
        }
        if (list.isEmpty() && lastError != null) {
            throw lastError;
        }
        return list;
    }

    // endregion

    private static MediaCollection collection(String name, String tintHex) {
        return new MediaCollection(slug(name), name, Color.parseColor(tintHex));
    }

    private static String slug(String text) {
        return text.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "-");
    }
}
