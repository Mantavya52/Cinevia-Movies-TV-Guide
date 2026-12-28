package com.example.reelgood.ui.discover;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.reelgood.data.model.Country;
import com.example.reelgood.data.model.DiscoverRail;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.Person;
import com.example.reelgood.data.model.ServiceShowcase;
import com.example.reelgood.data.model.StreamingService;

import java.util.List;

/**
 * One section of the Discover list. Each nested type maps to one view type in DiscoverAdapter.
 * Sections are immutable: when data arrives the ViewModel publishes a new item, and
 * {@link #getKey()} / {@link #hasSameContent} let the adapter update just that section.
 */
public abstract class DiscoverItem {

    public static final int TYPE_SERVICES_HEADER = 0;
    public static final int TYPE_LINK = 1;
    public static final int TYPE_RAIL = 2;
    public static final int TYPE_PEOPLE = 3;
    public static final int TYPE_SHOWCASES = 4;
    public static final int TYPE_COLLECTIONS = 5;
    public static final int TYPE_PROMO = 6;
    public static final int TYPE_ERROR = 7;

    private DiscoverItem() {
    }

    public abstract int getType();

    /** Stays the same for a section while its content changes (e.g. loading -> loaded). */
    @NonNull
    public abstract String getKey();

    /**
     * True when both show the same thing. Lists are compared by reference: the ViewModel
     * creates a new list only when a section's data changes.
     */
    public abstract boolean hasSameContent(@NonNull DiscoverItem other);

    /** "Browse Your Services" title, country flag and the picked-service badges. */
    public static final class ServicesHeader extends DiscoverItem {
        public final List<StreamingService> services;
        public final Country country;

        public ServicesHeader(@NonNull List<StreamingService> services, @NonNull Country country) {
            this.services = services;
            this.country = country;
        }

        @Override
        public int getType() {
            return TYPE_SERVICES_HEADER;
        }

        @NonNull
        @Override
        public String getKey() {
            return "services";
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof ServicesHeader
                    && services == ((ServicesHeader) other).services
                    && country == ((ServicesHeader) other).country;
        }
    }

    /** "Movies" / "TV Shows" / "Recently Added to Services" row. */
    public static final class Link extends DiscoverItem {
        @DrawableRes
        public final int iconRes;
        @StringRes
        public final int titleRes;

        public Link(@DrawableRes int iconRes, @StringRes int titleRes) {
            this.iconRes = iconRes;
            this.titleRes = titleRes;
        }

        @Override
        public int getType() {
            return TYPE_LINK;
        }

        @NonNull
        @Override
        public String getKey() {
            return "link:" + titleRes;
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof Link
                    && iconRes == ((Link) other).iconRes
                    && titleRes == ((Link) other).titleRes;
        }
    }

    /** Titled row of poster cards with "View All". Shows placeholder cards while loading. */
    public static final class Rail extends DiscoverItem {
        public final DiscoverRail rail;
        public final List<MediaItem> items;
        public final boolean loading;

        public Rail(@NonNull DiscoverRail rail, @NonNull List<MediaItem> items, boolean loading) {
            this.rail = rail;
            this.items = items;
            this.loading = loading;
        }

        @StringRes
        public int getTitleRes() {
            return rail.getTitleRes();
        }

        @Override
        public int getType() {
            return TYPE_RAIL;
        }

        @NonNull
        @Override
        public String getKey() {
            return "rail:" + rail.name();
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof Rail
                    && rail == ((Rail) other).rail
                    && loading == ((Rail) other).loading
                    && items == ((Rail) other).items;
        }
    }

    /** "Popular Actors & Directors" two-row grid. Shows placeholder cards while loading. */
    public static final class People extends DiscoverItem {
        @StringRes
        public final int titleRes;
        public final List<Person> people;
        public final boolean loading;

        public People(@StringRes int titleRes, @NonNull List<Person> people, boolean loading) {
            this.titleRes = titleRes;
            this.people = people;
            this.loading = loading;
        }

        @Override
        public int getType() {
            return TYPE_PEOPLE;
        }

        @NonNull
        @Override
        public String getKey() {
            return "people";
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof People
                    && titleRes == ((People) other).titleRes
                    && loading == ((People) other).loading
                    && people == ((People) other).people;
        }
    }

    /** "Browse by Service" cards. While loading, the cards have empty poster slots. */
    public static final class Showcases extends DiscoverItem {
        @StringRes
        public final int titleRes;
        public final List<ServiceShowcase> showcases;
        public final boolean loading;

        public Showcases(@StringRes int titleRes, @NonNull List<ServiceShowcase> showcases,
                         boolean loading) {
            this.titleRes = titleRes;
            this.showcases = showcases;
            this.loading = loading;
        }

        @Override
        public int getType() {
            return TYPE_SHOWCASES;
        }

        @NonNull
        @Override
        public String getKey() {
            return "showcases";
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof Showcases
                    && titleRes == ((Showcases) other).titleRes
                    && loading == ((Showcases) other).loading
                    && showcases == ((Showcases) other).showcases;
        }
    }

    /** "Featured Collections" cards. */
    public static final class FeaturedCollections extends DiscoverItem {
        @StringRes
        public final int titleRes;
        public final List<MediaCollection> collections;

        public FeaturedCollections(@StringRes int titleRes,
                                   @NonNull List<MediaCollection> collections) {
            this.titleRes = titleRes;
            this.collections = collections;
        }

        @Override
        public int getType() {
            return TYPE_COLLECTIONS;
        }

        @NonNull
        @Override
        public String getKey() {
            return "collections";
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof FeaturedCollections
                    && titleRes == ((FeaturedCollections) other).titleRes
                    && collections == ((FeaturedCollections) other).collections;
        }
    }

    /** Search Party / Roulette card. */
    public static final class Promo extends DiscoverItem {
        @DrawableRes
        public final int iconRes;
        @StringRes
        public final int titleRes;
        @StringRes
        public final int bodyRes;
        @StringRes
        public final int buttonRes;

        public Promo(@DrawableRes int iconRes, @StringRes int titleRes,
                     @StringRes int bodyRes, @StringRes int buttonRes) {
            this.iconRes = iconRes;
            this.titleRes = titleRes;
            this.bodyRes = bodyRes;
            this.buttonRes = buttonRes;
        }

        @Override
        public int getType() {
            return TYPE_PROMO;
        }

        @NonNull
        @Override
        public String getKey() {
            return "promo:" + titleRes;
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof Promo
                    && iconRes == ((Promo) other).iconRes
                    && titleRes == ((Promo) other).titleRes
                    && bodyRes == ((Promo) other).bodyRes
                    && buttonRes == ((Promo) other).buttonRes;
        }
    }

    /** "Couldn't load" message with Retry, shown where the first failed section would be. */
    public static final class LoadError extends DiscoverItem {
        @Override
        public int getType() {
            return TYPE_ERROR;
        }

        @NonNull
        @Override
        public String getKey() {
            return "error";
        }

        @Override
        public boolean hasSameContent(@NonNull DiscoverItem other) {
            return other instanceof LoadError;
        }
    }
}
