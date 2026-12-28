package com.example.reelgood.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Where a title can be watched, per country ({@code /movie/{id}/watch/providers}).
 * TMDB gets this data from JustWatch, which has to be credited in the app.
 */
public final class TmdbWatchProviders {

    @SerializedName("results")
    private Map<String, Region> results;

    /** Offers in one country (ISO 3166-1 code such as "US"), or null when there are none. */
    @Nullable
    public Region getRegion(@NonNull String countryCode) {
        return results != null ? results.get(countryCode) : null;
    }

    /** Offers in one country, grouped by how they are paid for. */
    public static final class Region {

        /** TMDB page listing every way to watch the title in this country (links to each service). */
        @SerializedName("link")
        private String link;

        /** Subscription services. */
        @SerializedName("flatrate")
        private List<Provider> flatrate;

        /** Free without ads (often library services). */
        @SerializedName("free")
        private List<Provider> free;

        /** Free with ads. */
        @SerializedName("ads")
        private List<Provider> ads;

        @SerializedName("rent")
        private List<Provider> rent;

        @SerializedName("buy")
        private List<Provider> buy;

        @androidx.annotation.Nullable
        public String getLink() {
            return link;
        }

        @NonNull
        public List<Provider> getFlatrate() {
            return orEmpty(flatrate);
        }

        @NonNull
        public List<Provider> getFree() {
            return orEmpty(free);
        }

        @NonNull
        public List<Provider> getAds() {
            return orEmpty(ads);
        }

        @NonNull
        public List<Provider> getRent() {
            return orEmpty(rent);
        }

        @NonNull
        public List<Provider> getBuy() {
            return orEmpty(buy);
        }

        private static List<Provider> orEmpty(@Nullable List<Provider> list) {
            return list != null ? list : Collections.emptyList();
        }
    }

    /** A streaming service, store or channel. TMDB lists them by display priority. */
    public static final class Provider {

        @SerializedName("provider_id")
        private int providerId;

        @SerializedName("provider_name")
        private String providerName;

        public int getProviderId() {
            return providerId;
        }

        @Nullable
        public String getProviderName() {
            return providerName;
        }
    }
}
