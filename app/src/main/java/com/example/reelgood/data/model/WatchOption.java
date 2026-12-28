package com.example.reelgood.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.reelgood.R;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** One service a title can be watched on, and how (subscription, free, rent, buy). */
public final class WatchOption {

    /** TMDB's monetization groups. */
    public enum Offer { SUBSCRIPTION, FREE, ADS, RENT, BUY }

    public final StreamingService service;
    public final Set<Offer> offers;

    public WatchOption(@NonNull StreamingService service, @NonNull Set<Offer> offers) {
        this.service = service;
        this.offers = Collections.unmodifiableSet(EnumSet.copyOf(offers));
    }

    /** Watched without paying extra (free, with ads). */
    public boolean isFree() {
        return offers.contains(Offer.FREE) || offers.contains(Offer.ADS);
    }

    public boolean isSubscription() {
        return offers.contains(Offer.SUBSCRIPTION);
    }

    /** "Subscription", "Free", "Rent", "Buy", "Rent/Buy" or "Multiple". */
    @StringRes
    public int getLabelRes() {
        boolean free = isFree();
        boolean subscription = isSubscription();
        boolean rent = offers.contains(Offer.RENT);
        boolean buy = offers.contains(Offer.BUY);
        int kinds = (free ? 1 : 0) + (subscription ? 1 : 0) + (rent || buy ? 1 : 0);
        if (kinds > 1) {
            return R.string.offer_multiple;
        }
        if (subscription) {
            return R.string.offer_subscription;
        }
        if (free) {
            return R.string.offer_free;
        }
        if (rent && buy) {
            return R.string.offer_rent_buy;
        }
        return rent ? R.string.offer_rent : R.string.offer_buy;
    }
}
