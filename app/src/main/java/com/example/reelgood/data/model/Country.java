package com.example.reelgood.data.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

/** A country the user can pick; decides which services and titles are shown. */
public final class Country {

    private final String code;
    private final String name;
    @DrawableRes
    private final int flagRes;

    public Country(@NonNull String code, @NonNull String name, @DrawableRes int flagRes) {
        this.code = code;
        this.name = name;
        this.flagRes = flagRes;
    }

    @NonNull
    public String getCode() {
        return code;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @DrawableRes
    public int getFlagRes() {
        return flagRes;
    }
}
