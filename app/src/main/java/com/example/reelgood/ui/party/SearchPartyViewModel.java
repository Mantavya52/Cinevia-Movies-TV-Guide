package com.example.reelgood.ui.party;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.SortOption;
import com.example.reelgood.data.repository.LoadCallback;
import com.example.reelgood.data.repository.PicksRepository;
import com.example.reelgood.data.repository.SelectionRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Search Party on one phone: each player in turn swipes the same deck; a title every
 * player liked is a match. Changing players or settings starts a new round.
 */
public class SearchPartyViewModel extends ViewModel {

    private static final String TAG = "SearchPartyViewModel";
    /** Cards per round: enough to find a match, short enough for everyone to finish. */
    static final int DECK_SIZE = 20;

    public enum Phase { INTRO, LOADING, EMPTY, FAILED, SWIPING, PASS, DONE }

    /** Everything the Swipe tab shows. */
    public static final class Round {
        public final Phase phase;
        public final int player;
        public final int card;
        public final int deckSize;
        @Nullable
        public final MediaItem current;

        Round(@NonNull Phase phase, int player, int card, int deckSize,
              @Nullable MediaItem current) {
            this.phase = phase;
            this.player = player;
            this.card = card;
            this.deckSize = deckSize;
            this.current = current;
        }
    }

    private final MutableLiveData<Round> round = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> matches =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<String>> players = new MutableLiveData<>();
    /** A title that just became a match; cleared once shown. */
    private final MutableLiveData<MediaItem> newMatch = new MutableLiveData<>();

    private final List<MediaItem> deck = new ArrayList<>();
    /** Liked titles per player, by item key. */
    private final List<Set<String>> likes = new ArrayList<>();
    private BrowseQuery.Scope scope = BrowseQuery.Scope.BOTH;
    private SortOption sort = SortOption.DEFAULT;
    private FilterState filters = FilterState.any();
    private Phase phase = Phase.INTRO;
    private int player;
    private int card;
    private int generation;
    private boolean cleared;

    /** Sets the first player's name ("You") once. */
    public void init(@NonNull String you) {
        if (players.getValue() == null) {
            List<String> list = new ArrayList<>();
            list.add(you);
            players.setValue(Collections.unmodifiableList(list));
            publish();
        }
    }

    @NonNull
    public LiveData<Round> getRound() {
        return round;
    }

    @NonNull
    public LiveData<List<MediaItem>> getMatches() {
        return matches;
    }

    @NonNull
    public LiveData<List<String>> getPlayers() {
        return players;
    }

    @NonNull
    public LiveData<MediaItem> getNewMatch() {
        return newMatch;
    }

    public void matchShown() {
        newMatch.setValue(null);
    }

    @NonNull
    public BrowseQuery.Scope getScope() {
        return scope;
    }

    @NonNull
    public SortOption getSort() {
        return sort;
    }

    @NonNull
    public FilterState getFilters() {
        return filters;
    }

    public void setPlayers(@NonNull List<String> names) {
        List<String> current = players.getValue();
        if (current != null && current.equals(names)) {
            return;
        }
        players.setValue(Collections.unmodifiableList(new ArrayList<>(names)));
        resetRound();
    }

    public void setSort(@NonNull SortOption option) {
        if (sort != option) {
            sort = option;
            resetRound();
        }
    }

    public void setFilters(@NonNull FilterState newFilters, @NonNull BrowseQuery.Scope newScope) {
        filters = newFilters;
        scope = newScope;
        resetRound();
    }

    /** Back to the intro card: a new deck loads when swiping starts. */
    public void resetRound() {
        generation++;
        deck.clear();
        likes.clear();
        player = 0;
        card = 0;
        phase = Phase.INTRO;
        matches.setValue(Collections.emptyList());
        publish();
    }

    /** "Start Swiping" on the intro or pass-the-phone card. */
    public void start() {
        if (phase == Phase.PASS) {
            phase = Phase.SWIPING;
            publish();
        } else if (deck.isEmpty()) {
            loadDeck();
        } else {
            phase = Phase.SWIPING;
            publish();
        }
    }

    private void loadDeck() {
        int loadGeneration = ++generation;
        phase = Phase.LOADING;
        publish();
        SelectionRepository selection = SelectionRepository.getInstance();
        PicksRepository.getInstance().loadDeck(scope, sort, filters, selection.getProviderIds(),
                selection.getRegion(), new LoadCallback<List<MediaItem>>() {
                    @Override
                    public void onLoaded(@NonNull List<MediaItem> result) {
                        if (cleared || loadGeneration != generation) {
                            return;
                        }
                        deck.clear();
                        deck.addAll(result.subList(0, Math.min(DECK_SIZE, result.size())));
                        likes.clear();
                        List<String> names = players.getValue();
                        int count = names != null ? names.size() : 1;
                        for (int i = 0; i < count; i++) {
                            likes.add(new HashSet<>());
                        }
                        player = 0;
                        card = 0;
                        phase = deck.isEmpty() ? Phase.EMPTY : Phase.SWIPING;
                        publish();
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        if (cleared || loadGeneration != generation) {
                            return;
                        }
                        Log.w(TAG, "Search Party deck failed to load", error);
                        phase = Phase.FAILED;
                        publish();
                    }
                });
    }

    /** The current player's vote on the current card. */
    public void vote(boolean like) {
        if (phase != Phase.SWIPING || card >= deck.size()) {
            return;
        }
        MediaItem item = deck.get(card);
        if (like) {
            likes.get(player).add(item.getKey());
            if (player == likes.size() - 1 && likes.size() > 1 && likedByAll(item)) {
                newMatch.setValue(item);
            }
        }
        card++;
        if (card >= deck.size()) {
            if (player + 1 < likes.size()) {
                player++;
                card = 0;
                phase = Phase.PASS;
            } else {
                phase = Phase.DONE;
            }
        }
        updateMatches();
        publish();
    }

    private boolean likedByAll(MediaItem item) {
        for (Set<String> playerLikes : likes) {
            if (!playerLikes.contains(item.getKey())) {
                return false;
            }
        }
        return true;
    }

    /** Matches count once the last player has voted on a card. */
    private void updateMatches() {
        if (likes.isEmpty()) {
            return;
        }
        boolean lastPlayer = player == likes.size() - 1 || phase == Phase.DONE;
        int voted = phase == Phase.DONE ? deck.size() : (lastPlayer ? card : 0);
        List<MediaItem> list = new ArrayList<>();
        for (int i = 0; i < voted; i++) {
            if (likedByAll(deck.get(i))) {
                list.add(deck.get(i));
            }
        }
        matches.setValue(Collections.unmodifiableList(list));
    }

    public boolean isRoundDone() {
        return phase == Phase.DONE;
    }

    private void publish() {
        MediaItem current = phase == Phase.SWIPING && card < deck.size() ? deck.get(card) : null;
        round.setValue(new Round(phase, player, card, deck.size(), current));
    }

    @Override
    protected void onCleared() {
        cleared = true;
    }
}
