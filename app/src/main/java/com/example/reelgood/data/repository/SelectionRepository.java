package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.data.model.Country;
import com.example.reelgood.data.model.ServiceSection;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.TmdbProviders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The user's country and picked services, as saved during onboarding or in Settings.
 * Turns the stored ids into Country / StreamingService objects for the screens.
 */
public final class SelectionRepository {

    private static SelectionRepository instance;

    private final UserPreferences prefs;
    private final ServiceRepository services;
    private final CountryRepository countries;

    private SelectionRepository() {
        prefs = UserPreferences.getInstance();
        services = ServiceRepository.getInstance();
        countries = CountryRepository.getInstance();
    }

    @NonNull
    public static synchronized SelectionRepository getInstance() {
        if (instance == null) {
            instance = new SelectionRepository();
        }
        return instance;
    }

    @NonNull
    public Country getCountry() {
        Country country = countries.findByCode(prefs.getCountryCode());
        if (country == null) {
            country = countries.findByCode(UserPreferences.DEFAULT_COUNTRY);
        }
        return country != null ? country : countries.getCountries().get(0);
    }

    @NonNull
    public String getRegion() {
        return getCountry().getCode();
    }

    /** Picked services in the order of the services screen, each once. */
    @NonNull
    public List<StreamingService> getServices() {
        Set<String> ids = prefs.getServiceIds();
        Set<String> added = new HashSet<>();
        List<StreamingService> list = new ArrayList<>();
        for (ServiceSection section : services.getSections()) {
            for (StreamingService service : section.getServices()) {
                if (ids.contains(service.getId()) && added.add(service.getId())) {
                    list.add(service);
                }
            }
        }
        return Collections.unmodifiableList(list);
    }

    @NonNull
    public Set<String> getServiceIds() {
        return prefs.getServiceIds();
    }

    public void setCountry(@NonNull String code) {
        prefs.setCountryCode(code);
    }

    public void setServiceIds(@NonNull Set<String> ids) {
        prefs.setServiceIds(ids);
    }

    /** Changes whenever the country or services change. */
    @NonNull
    public LiveData<Integer> getVersion() {
        return prefs.getSelectionVersion();
    }

    /**
     * TMDB provider ids covering the picked services, for "on my services" lists.
     * The free bundle stands for every free service. Empty when nothing maps.
     */
    @NonNull
    public Set<Integer> getProviderIds() {
        Set<Integer> ids = new LinkedHashSet<>();
        for (StreamingService service : getServices()) {
            if (service.isFreeBundle()) {
                ids.addAll(TmdbProviders.freeProviderIds());
            } else {
                ids.addAll(TmdbProviders.providerIds(service.getName()));
            }
        }
        return ids;
    }
}
