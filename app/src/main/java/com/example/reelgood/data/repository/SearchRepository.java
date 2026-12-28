package com.example.reelgood.data.repository;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.example.reelgood.data.model.CreditPerson;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.PageResult;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.TmdbMapper;
import com.example.reelgood.data.remote.dto.TmdbMedia;
import com.example.reelgood.data.remote.dto.TmdbPage;
import com.example.reelgood.data.remote.dto.TmdbPerson;

import java.util.ArrayList;
import java.util.List;

/** Search for titles (TV & Movies tab) and people (Cast & Crew tab). */
public final class SearchRepository {

    private static final int MAX_PAGES = 500;
    private static final int KNOWN_FOR_SHOWN = 2;

    private static SearchRepository instance;

    private final TmdbApiService api;

    private SearchRepository() {
        api = RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized SearchRepository getInstance() {
        if (instance == null) {
            instance = new SearchRepository();
        }
        return instance;
    }

    public void searchTitles(@NonNull String query, int page,
                             @NonNull LoadCallback<PageResult<MediaItem>> callback) {
        TmdbTasks.run(() -> {
            TmdbPage<TmdbMedia> result = TmdbTasks.execute(api.searchMulti(query, page));
            List<MediaItem> items = TmdbMapper.toMixedItems(result.getResults(),
                    result.getResults().size());
            return new PageResult<>(items, page, Math.min(result.getTotalPages(), MAX_PAGES));
        }, callback);
    }

    public void searchPeople(@NonNull String query, int page,
                             @NonNull LoadCallback<PageResult<CreditPerson>> callback) {
        TmdbTasks.run(() -> {
            TmdbPage<TmdbPerson> result = TmdbTasks.execute(api.searchPeople(query, page));
            List<CreditPerson> people = new ArrayList<>();
            for (TmdbPerson person : result.getResults()) {
                if (person.getName() != null) {
                    people.add(new CreditPerson(person.getId(), person.getName(),
                            person.getProfilePath(), knownFor(person)));
                }
            }
            return new PageResult<>(people, page, Math.min(result.getTotalPages(), MAX_PAGES));
        }, callback);
    }

    /** "Acting · The Matrix, John Wick". */
    private static String knownFor(TmdbPerson person) {
        List<String> titles = new ArrayList<>();
        for (TmdbMedia media : person.getKnownFor()) {
            String title = TmdbMapper.firstNonEmpty(media.getTitle(), media.getName());
            if (title != null && titles.size() < KNOWN_FOR_SHOWN) {
                titles.add(title);
            }
        }
        String department = person.getKnownForDepartment();
        if (titles.isEmpty()) {
            return department;
        }
        String joined = TextUtils.join(", ", titles);
        return department != null ? department + " · " + joined : joined;
    }
}
