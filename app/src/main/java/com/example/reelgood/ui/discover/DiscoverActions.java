package com.example.reelgood.ui.discover;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.reelgood.data.model.DiscoverRail;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.Person;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.ui.common.PosterAdapter;

/** Every tap on the Discover list; handled by DiscoverFragment. */
interface DiscoverActions extends PosterAdapter.Listener {

    void onEditServices();

    void onEditCountry();

    /** "Movies", "TV Shows" or "Recently Added to Services". */
    void onLink(@StringRes int titleRes);

    void onViewAll(@NonNull DiscoverRail rail);

    void onPerson(@NonNull Person person);

    void onService(@NonNull StreamingService service);

    void onCollection(@NonNull MediaCollection collection);

    /** The Search Party or Roulette card's button. */
    void onPromo(@StringRes int titleRes, @NonNull View button);

    /** Loads the sections that failed again. */
    void onRetry();
}
