package com.example.reelgood.ui.person;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.PersonDetails;
import com.example.reelgood.data.repository.LoadCallback;
import com.example.reelgood.data.repository.PersonRepository;

/** Loads one person's page from TMDB. */
public class PersonViewModel extends ViewModel {

    private static final String TAG = "PersonViewModel";

    private final MutableLiveData<PersonDetails> person = new MutableLiveData<>();
    private final MutableLiveData<Boolean> failed = new MutableLiveData<>(false);
    private int personId = -1;
    private boolean cleared;

    public void init(int id) {
        if (personId == id) {
            return;
        }
        personId = id;
        load();
    }

    public void load() {
        failed.setValue(false);
        PersonRepository.getInstance().loadPerson(personId, new LoadCallback<PersonDetails>() {
            @Override
            public void onLoaded(@NonNull PersonDetails result) {
                if (!cleared) {
                    person.setValue(result);
                }
            }

            @Override
            public void onFailed(@NonNull Exception error) {
                Log.w(TAG, "Person failed to load", error);
                if (!cleared) {
                    failed.setValue(true);
                }
            }
        });
    }

    @NonNull
    public LiveData<PersonDetails> getPerson() {
        return person;
    }

    @NonNull
    public LiveData<Boolean> getFailed() {
        return failed;
    }

    @Override
    protected void onCleared() {
        cleared = true;
    }
}
