package com.example.reelgood.ui.country;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.Country;
import com.example.reelgood.data.repository.CountryRepository;

import java.util.List;

/** Holds the country list and the user's current pick (survives rotation). */
public class SelectCountryViewModel extends ViewModel {

    private final CountryRepository repository = CountryRepository.getInstance();
    private final MutableLiveData<String> selectedCode = new MutableLiveData<>(null);

    @NonNull
    public List<Country> getCountries() {
        return repository.getCountries();
    }

    /** Code of the selected country, or null when nothing is picked yet. */
    @NonNull
    public LiveData<String> getSelectedCode() {
        return selectedCode;
    }

    /** Starts on the saved country (edit mode); ignored once something is picked. */
    public void preselect(@NonNull String code) {
        if (selectedCode.getValue() == null) {
            selectedCode.setValue(code);
        }
    }

    public void select(@NonNull Country country) {
        selectedCode.setValue(country.getCode());
    }
}
