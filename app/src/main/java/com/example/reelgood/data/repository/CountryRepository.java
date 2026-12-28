package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.model.Country;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Source of supported countries. Data is local for now; screens only talk to this
 * class, so it can later be backed by an API without touching the UI.
 */
public final class CountryRepository {

    private static CountryRepository instance;

    private final List<Country> countries = Collections.unmodifiableList(Arrays.asList(
            new Country("AU", "Australia", R.drawable.flag_au),
            new Country("CA", "Canada", R.drawable.flag_ca),
            new Country("NZ", "New Zealand", R.drawable.flag_nz),
            new Country("GB", "United Kingdom", R.drawable.flag_gb),
            new Country("US", "United States of America", R.drawable.flag_us)
    ));

    private CountryRepository() {
    }

    @NonNull
    public static synchronized CountryRepository getInstance() {
        if (instance == null) {
            instance = new CountryRepository();
        }
        return instance;
    }

    @NonNull
    public List<Country> getCountries() {
        return countries;
    }

    /** Country with this ISO code (e.g. "US"), or null. */
    @Nullable
    public Country findByCode(@NonNull String code) {
        for (Country country : countries) {
            if (country.getCode().equals(code)) {
                return country;
            }
        }
        return null;
    }
}
