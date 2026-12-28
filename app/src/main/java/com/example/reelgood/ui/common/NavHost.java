package com.example.reelgood.ui.common;

import androidx.annotation.NonNull;

import com.example.reelgood.ui.main.MainTab;

/** A screen with the bottom navigation bar: tells which tab it belongs to. */
public interface NavHost {

    @NonNull
    MainTab getNavTab();
}
