package com.example.reelgood.ui.roulette;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.repository.LoadCallback;
import com.example.reelgood.data.repository.PicksRepository;
import com.example.reelgood.data.repository.SelectionRepository;

import java.util.HashSet;
import java.util.Set;

/** Roulette: one random title on the user's services that matches the filters. */
public class RouletteViewModel extends ViewModel {

    private static final String TAG = "RouletteViewModel";

    public enum Phase { IDLE, SPINNING, RESULT, NONE, FAILED }

    /** Phase plus the picked title (RESULT only). */
    public static final class State {
        public final Phase phase;
        @Nullable
        public final MediaItem pick;

        State(@NonNull Phase phase, @Nullable MediaItem pick) {
            this.phase = phase;
            this.pick = pick;
        }
    }

    private final MutableLiveData<State> state = new MutableLiveData<>(new State(Phase.IDLE, null));
    /** Titles already picked this visit, skipped when possible. */
    private final Set<String> picked = new HashSet<>();
    private BrowseQuery.Scope scope = BrowseQuery.Scope.BOTH;
    private FilterState filters = FilterState.any();
    private int generation;
    private boolean cleared;

    @NonNull
    public LiveData<State> getState() {
        return state;
    }

    @NonNull
    public BrowseQuery.Scope getScope() {
        return scope;
    }

    @NonNull
    public FilterState getFilters() {
        return filters;
    }

    public void setFilters(@NonNull FilterState newFilters, @NonNull BrowseQuery.Scope newScope) {
        filters = newFilters;
        scope = newScope;
    }

    public void spin() {
        State current = state.getValue();
        if (current != null && current.phase == Phase.SPINNING) {
            return;
        }
        int spinGeneration = ++generation;
        state.setValue(new State(Phase.SPINNING, null));
        SelectionRepository selection = SelectionRepository.getInstance();
        PicksRepository.getInstance().spin(scope, filters, selection.getProviderIds(),
                selection.getRegion(), new HashSet<>(picked), new LoadCallback<MediaItem>() {
                    @Override
                    public void onLoaded(@NonNull MediaItem result) {
                        if (cleared || spinGeneration != generation) {
                            return;
                        }
                        picked.add(result.getKey());
                        state.setValue(new State(Phase.RESULT, result));
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        if (cleared || spinGeneration != generation) {
                            return;
                        }
                        Log.w(TAG, "Spin failed", error);
                        boolean none = error instanceof PicksRepository.NoMatchException;
                        state.setValue(new State(none ? Phase.NONE : Phase.FAILED, null));
                    }
                });
    }

    @Override
    protected void onCleared() {
        cleared = true;
    }
}
