package com.example.reelgood.data.repository;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.model.WatchOption;
import com.example.reelgood.data.remote.TmdbProviders;
import com.example.reelgood.data.remote.dto.TmdbWatchProviders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Turns TMDB's watch providers for one country (JustWatch data) into the app's services,
 * with the user's own services first.
 */
public final class WatchOptions {

    private static final int GENERIC_BADGE = Color.parseColor("#5B6066");
    private static final int MAX_BADGE_CHARS = 10;

    private WatchOptions() {
    }

    /**
     * Every way to watch, one entry per service. Order: the user's services, then
     * subscription, free, rent and buy (TMDB already orders each group by priority).
     *
     * @param keepUnknown also list providers the app has no badge for, with a grey badge
     */
    @NonNull
    public static List<WatchOption> build(@Nullable TmdbWatchProviders.Region region,
                                          @NonNull List<StreamingService> picked,
                                          boolean keepUnknown) {
        if (region == null) {
            return Collections.emptyList();
        }
        Map<String, StreamingService> services = new LinkedHashMap<>();
        Map<String, Set<WatchOption.Offer>> offers = new LinkedHashMap<>();
        add(services, offers, region.getFlatrate(), WatchOption.Offer.SUBSCRIPTION, keepUnknown);
        add(services, offers, region.getAds(), WatchOption.Offer.ADS, keepUnknown);
        add(services, offers, region.getFree(), WatchOption.Offer.FREE, keepUnknown);
        add(services, offers, region.getRent(), WatchOption.Offer.RENT, keepUnknown);
        add(services, offers, region.getBuy(), WatchOption.Offer.BUY, keepUnknown);

        List<WatchOption> mine = new ArrayList<>();
        List<WatchOption> others = new ArrayList<>();
        for (Map.Entry<String, StreamingService> entry : services.entrySet()) {
            WatchOption option = new WatchOption(entry.getValue(), offers.get(entry.getKey()));
            if (isPicked(option, picked)) {
                mine.add(option);
            } else {
                others.add(option);
            }
        }
        mine.addAll(others);
        return mine;
    }

    /** The service to show on a poster: the first of {@link #build}, or null when none. */
    @Nullable
    public static StreamingService best(@Nullable TmdbWatchProviders.Region region,
                                        @NonNull List<StreamingService> picked) {
        List<WatchOption> options = build(region, picked, false);
        return options.isEmpty() ? null : options.get(0).service;
    }

    /** True when the title is included with one of the user's services (or free with the bundle). */
    public static boolean isOnServices(@Nullable TmdbWatchProviders.Region region,
                                       @NonNull List<StreamingService> picked) {
        for (WatchOption option : build(region, picked, false)) {
            if (isPicked(option, picked) && (option.isSubscription() || option.isFree())) {
                return true;
            }
        }
        return false;
    }

    /** The user has this service, or it is free and they picked the free bundle. */
    public static boolean isPicked(@NonNull WatchOption option,
                                   @NonNull List<StreamingService> picked) {
        for (StreamingService service : picked) {
            if (service.getId().equals(option.service.getId())
                    || (service.isFreeBundle() && option.isFree())) {
                return true;
            }
        }
        return false;
    }

    private static void add(Map<String, StreamingService> services,
                            Map<String, Set<WatchOption.Offer>> offers,
                            List<TmdbWatchProviders.Provider> providers,
                            WatchOption.Offer offer, boolean keepUnknown) {
        ServiceRepository repository = ServiceRepository.getInstance();
        boolean free = offer == WatchOption.Offer.FREE || offer == WatchOption.Offer.ADS;
        Set<Integer> seenProviders = new HashSet<>();
        for (TmdbWatchProviders.Provider provider : providers) {
            if (!seenProviders.add(provider.getProviderId())) {
                continue;
            }
            String name = TmdbProviders.serviceName(provider.getProviderId(), free);
            StreamingService service = name != null ? repository.findByName(name) : null;
            if (service == null && keepUnknown && provider.getProviderName() != null) {
                service = generic(provider.getProviderId(), provider.getProviderName());
            }
            if (service == null) {
                continue;
            }
            services.put(service.getId(), service);
            Set<WatchOption.Offer> set = offers.get(service.getId());
            if (set == null) {
                set = EnumSet.noneOf(WatchOption.Offer.class);
                offers.put(service.getId(), set);
            }
            set.add(offer);
        }
    }

    /** A provider the app has no badge for (e.g. DIRECTV STREAM): grey badge with its name. */
    private static StreamingService generic(int providerId, String providerName) {
        String label = providerName.length() <= MAX_BADGE_CHARS ? providerName
                : providerName.split(" ")[0];
        return new StreamingService("tmdb_" + providerId, providerName, null,
                label.toUpperCase(Locale.getDefault()), GENERIC_BADGE, Color.WHITE, false);
    }
}
