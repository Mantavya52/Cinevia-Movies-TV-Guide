package com.example.reelgood.ui.welcome;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Answers of the welcome screens. Kept in memory only, so rotation and "back" remember them;
 * they are never saved and nothing else in the app reads them. Only the language is used
 * (see AppLanguage).
 */
public class WelcomeViewModel extends ViewModel {

    private static final LocalDate START_DATE = LocalDate.of(2000, 1, 1);

    private final Map<WelcomeStep, Set<Integer>> picks = new EnumMap<>(WelcomeStep.class);
    private final MutableLiveData<Integer> changes = new MutableLiveData<>(0);
    private LocalDate birthDate = START_DATE;
    private int swipedCount;
    private int likedCount;

    /** Fires on every pick. */
    @NonNull
    LiveData<Integer> getChanges() {
        return changes;
    }

    /** Multi-choice pages switch the answer on/off; single-choice pages replace it. */
    void pick(@NonNull WelcomeStep step, int index) {
        Set<Integer> current = picksOf(step);
        if (!step.multiChoice) {
            current.clear();
            current.add(index);
        } else if (!current.remove(index)) {
            current.add(index);
        }
        Integer version = changes.getValue();
        changes.setValue(version == null ? 1 : version + 1);
    }

    /** Picks {@code index} at first; ignored when the page already has an answer. */
    public void startWith(@NonNull WelcomeStep step, int index) {
        picks.computeIfAbsent(step, key -> new HashSet<>(Collections.singleton(index)));
    }

    /** The answer of a single-choice page. */
    public int firstPick(@NonNull WelcomeStep step) {
        return picksOf(step).iterator().next();
    }

    boolean isPicked(@NonNull WelcomeStep step, int index) {
        return picksOf(step).contains(index);
    }

    int countPicks(@NonNull WelcomeStep step) {
        return picksOf(step).size();
    }

    boolean isComplete(@NonNull WelcomeStep step) {
        return countPicks(step) >= step.minPicks;
    }

    @NonNull
    LocalDate getBirthDate() {
        return birthDate;
    }

    void setBirthDate(@NonNull LocalDate date) {
        birthDate = date;
    }

    int getSwipedCount() {
        return swipedCount;
    }

    int getLikedCount() {
        return likedCount;
    }

    void swipe(boolean liked) {
        swipedCount++;
        if (liked) {
            likedCount++;
        }
    }

    /** Pages with a question start with their first answers picked, as many as they need. */
    @NonNull
    private Set<Integer> picksOf(@NonNull WelcomeStep step) {
        return picks.computeIfAbsent(step, key -> {
            Set<Integer> start = new HashSet<>();
            for (int i = 0; i < key.minPicks; i++) {
                start.add(i);
            }
            return start;
        });
    }
}
