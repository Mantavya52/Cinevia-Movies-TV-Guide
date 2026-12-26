package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import java.util.Collections;
import java.util.List;

/** A titled group of services ("Popular", "Free", ...) on the Selected Services screen. */
public final class ServiceSection {

    @StringRes
    private final int titleRes;
    private final List<StreamingService> services;

    public ServiceSection(@StringRes int titleRes, @NonNull List<StreamingService> services) {
        this.titleRes = titleRes;
        this.services = Collections.unmodifiableList(services);
    }

    @StringRes
    public int getTitleRes() {
        return titleRes;
    }

    @NonNull
    public List<StreamingService> getServices() {
        return services;
    }
}
