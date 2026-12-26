package com.example.reelgood.ui.services;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.reelgood.data.model.StreamingService;

/**
 * One row of the flattened services list: the intro block, a section header or a service card.
 */
public final class ServiceListItem {

    public static final int TYPE_INTRO = 0;
    public static final int TYPE_HEADER = 1;
    public static final int TYPE_SERVICE = 2;

    private final int type;
    @StringRes
    private final int headerTitleRes;
    @Nullable
    private final StreamingService service;

    private ServiceListItem(int type, @StringRes int headerTitleRes, @Nullable StreamingService service) {
        this.type = type;
        this.headerTitleRes = headerTitleRes;
        this.service = service;
    }

    @NonNull
    public static ServiceListItem intro() {
        return new ServiceListItem(TYPE_INTRO, 0, null);
    }

    @NonNull
    public static ServiceListItem header(@StringRes int titleRes) {
        return new ServiceListItem(TYPE_HEADER, titleRes, null);
    }

    @NonNull
    public static ServiceListItem service(@NonNull StreamingService service) {
        return new ServiceListItem(TYPE_SERVICE, 0, service);
    }

    public int getType() {
        return type;
    }

    @StringRes
    public int getHeaderTitleRes() {
        return headerTitleRes;
    }

    @Nullable
    public StreamingService getService() {
        return service;
    }
}
