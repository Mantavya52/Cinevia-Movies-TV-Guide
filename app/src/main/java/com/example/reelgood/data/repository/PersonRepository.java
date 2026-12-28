package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.PersonDetails;
import com.example.reelgood.data.remote.RetrofitClient;
import com.example.reelgood.data.remote.TmdbApiService;
import com.example.reelgood.data.remote.TmdbMapper;
import com.example.reelgood.data.remote.dto.TmdbMedia;
import com.example.reelgood.data.remote.dto.TmdbPersonDetails;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** An actor's or director's profile and credits. */
public final class PersonRepository {

    private static final int KNOWN_FOR_SIZE = 20;
    private static final int LIST_SIZE = 40;

    private static PersonRepository instance;

    private final TmdbApiService api;

    private PersonRepository() {
        api = RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized PersonRepository getInstance() {
        if (instance == null) {
            instance = new PersonRepository();
        }
        return instance;
    }

    public void loadPerson(int personId, @NonNull LoadCallback<PersonDetails> callback) {
        TmdbTasks.run(() -> fetchPerson(personId), callback);
    }

    private PersonDetails fetchPerson(int personId) throws IOException {
        TmdbPersonDetails person = TmdbTasks.execute(api.person(personId));
        List<TmdbMedia> credits = new ArrayList<>(person.getCast());
        credits.addAll(person.getCrew());

        // Most widely rated first for "Known For"; newest first for the full lists.
        List<TmdbMedia> byVotes = new ArrayList<>(credits);
        Collections.sort(byVotes, (a, b) -> Integer.compare(b.getVoteCount(), a.getVoteCount()));
        List<TmdbMedia> byDate = new ArrayList<>(credits);
        Collections.sort(byDate, Comparator.comparing(PersonRepository::dateOf,
                Comparator.nullsLast(Comparator.reverseOrder())));

        List<TmdbMedia> movies = new ArrayList<>();
        List<TmdbMedia> shows = new ArrayList<>();
        for (TmdbMedia media : byDate) {
            if (TmdbApiService.MOVIE.equals(media.getMediaType())) {
                movies.add(media);
            } else if (TmdbApiService.TV.equals(media.getMediaType())) {
                shows.add(media);
            }
        }

        String name = person.getName() != null ? person.getName() : "";
        return new PersonDetails(person.getId(), name, person.getProfilePath(),
                person.getKnownForDepartment(), person.getBirthday(), person.getDeathday(),
                person.getPlaceOfBirth(), emptyToNull(person.getBiography()),
                TmdbMapper.toMixedItems(byVotes, KNOWN_FOR_SIZE),
                TmdbMapper.toItems(movies, false, LIST_SIZE),
                TmdbMapper.toItems(shows, true, LIST_SIZE));
    }

    @Nullable
    private static String dateOf(TmdbMedia media) {
        String date = TmdbApiService.TV.equals(media.getMediaType())
                ? media.getFirstAirDate() : media.getReleaseDate();
        return date == null || date.isEmpty() ? null : date;
    }

    @Nullable
    private static String emptyToNull(@Nullable String text) {
        return text == null || text.trim().isEmpty() ? null : text.trim();
    }
}
