package com.example.reelgood.data.repository;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.model.ServiceSection;
import com.example.reelgood.data.model.StreamingService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Source of streaming services grouped into sections, matching the order in the reference app.
 * Local data for now (placeholder badges instead of real logos).
 */
public final class ServiceRepository {

    private static final String WHITE = "#FFFFFF";
    private static final String BLACK = "#000000";

    private static ServiceRepository instance;

    private final List<ServiceSection> sections;

    private ServiceRepository() {
        sections = Collections.unmodifiableList(Arrays.asList(
                new ServiceSection(R.string.section_popular, popular()),
                new ServiceSection(R.string.section_free, free()),
                new ServiceSection(R.string.section_subscription, subscription()),
                new ServiceSection(R.string.section_tv_everywhere, tvEverywhere())
        ));
    }

    @NonNull
    public static synchronized ServiceRepository getInstance() {
        if (instance == null) {
            instance = new ServiceRepository();
        }
        return instance;
    }

    @NonNull
    public List<ServiceSection> getSections() {
        return sections;
    }

    /** First service with this exact display name (e.g. "Tubi (Free)"), or null. */
    @Nullable
    public StreamingService findByName(@NonNull String name) {
        for (ServiceSection section : sections) {
            for (StreamingService service : section.getServices()) {
                if (service.getName().equals(name)) {
                    return service;
                }
            }
        }
        return null;
    }

    // region Section data

    private static List<StreamingService> popular() {
        List<StreamingService> list = new ArrayList<>();
        list.add(new StreamingService("free_bundle", "Free Services Bundle",
                "Over 2,000 shows and movies from services like FOX, CBS, ABC, Crackle, and More. May contain ads.",
                "FREE", Color.TRANSPARENT, Color.WHITE, true));
        list.add(svc("Netflix", "NETFLIX", "#E8E8E8", "#E50914"));
        list.add(svc("Prime Video", "prime video", "#1A242F", "#00A8E1"));
        list.add(svc("Hulu", "hulu", "#1CE783", WHITE));
        list.add(svc("Disney+", "Disney+", "#0E5C6E", WHITE));
        list.add(svc("HBO MAX", "HBO max", BLACK, WHITE));
        list.add(svc("Peacock Premium", "peacock", BLACK, WHITE));
        list.add(svc("Apple TV", "tv", BLACK, WHITE));
        list.add(svc("Paramount+", "Paramount+", "#0064FF", WHITE));
        list.add(svc("Discovery+", "discovery+", "#14171A", WHITE));
        list.add(svc("AMC+", "aMC+", "#0B2730", "#2CD5C4"));
        list.add(svc("Tubi (Free)", "tubi", "#7408FF", "#FFFF13"));
        list.add(svc("PlutoTV (Free)", "pluto tv", BLACK, WHITE));
        list.add(svc("Starz", "STARZ", BLACK, WHITE));
        list.add(svc("Freevee (Free)", "freevee", "#2A0F55", "#E7FF3F"));
        list.add(svc("fuboTV", "fubo", "#FA3D12", WHITE));
        list.add(svc("Philo", "philo", "#14171A", WHITE));
        list.add(svc("Angel Guild", "ANGEL", "#1C2A22", "#E7C26B"));
        list.add(svc("Fawesome", "FAWESOME", "#E5300E", WHITE));
        return list;
    }

    private static List<StreamingService> free() {
        return Arrays.asList(
                svc("PlutoTV (Free)", "pluto tv", BLACK, WHITE),
                svc("Tubi (Free)", "tubi", "#7408FF", "#FFFF13"),
                svc("Crackle (Free)", "CRACKLE", "#FF6A1A", WHITE),
                svc("Angel Studios (Free)", "ANGEL", "#14171A", WHITE),
                svc("Crunchyroll (Free)", "crunchyroll", "#F78C25", WHITE),
                svc("Freevee (Free)", "freevee", "#2A0F55", "#E7FF3F"),
                svc("Peacock (Free)", "peacock", BLACK, WHITE),
                svc("Plex (Free)", "plex", BLACK, WHITE),
                svc("Fandango at Home", "FANDANGO", "#14171A", "#3F8CFF"),
                svc("Cineverse (Free)", "CINEVERSE", "#0B1B4A", WHITE),
                svc("The Roku Channel (Free)", "Roku", "#662D91", WHITE),
                svc("PBS (Free)", "PBS", "#2638C4", WHITE),
                svc("The CW (Free)", "CW", "#2AADA5", WHITE),
                svc("CBS (Free)", "CBS", WHITE, "#0B5FE0"),
                svc("YouTube (Free)", "YouTube", "#FF0000", WHITE),
                svc("Fawesome", "FAWESOME", "#E5300E", WHITE)
        );
    }

    private static List<StreamingService> subscription() {
        return Arrays.asList(
                svc("FOX ONE", "FOX ONE", BLACK, WHITE),
                svc("AcornTV", "Acorn tv", "#0E3B33", WHITE),
                svc("AMC+", "aMC+", "#0B2730", "#2CD5C4"),
                svc("Apple TV", "tv", BLACK, WHITE),
                svc("BET+", "BET+", "#B00FD6", BLACK),
                svc("BritBox", "britbox", "#1A6E8A", WHITE),
                svc("Cinemax", "CINEMAX", WHITE, BLACK),
                svc("Cineverse", "CINEVERSE", "#0B1B4A", WHITE),
                svc("The Criterion Channel", "CRITERION", BLACK, WHITE),
                svc("Crunchyroll Premium", "crunchyroll", "#F78C25", WHITE),
                svc("Disney+", "Disney+", "#0E5C6E", WHITE),
                svc("Discovery+", "discovery+", "#14171A", WHITE),
                svc("Fandor", "FANDOR", BLACK, WHITE),
                svc("fuboTV", "fubo", "#FA3D12", WHITE),
                svc("Funimation", "funimation", "#5B2E9F", WHITE),
                svc("Hallmark+", "Hallmark+", WHITE, "#5B2A86"),
                svc("HBO MAX", "HBO max", BLACK, WHITE),
                svc("MGM+", "MGM+", BLACK, "#C9A65A"),
                svc("Hoopla", "hoopla", "#1E6FD9", WHITE),
                svc("Hulu", "hulu", "#1CE783", WHITE),
                svc("Netflix", "NETFLIX", "#E8E8E8", "#E50914"),
                svc("Kanopy", "kanopy", BLACK, "#E5443A"),
                svc("Mubi", "MUBI", "#0A1FA0", WHITE),
                svc("Netflix with Ads", "NETFLIX", "#E8E8E8", "#E50914"),
                svc("DIRECTV STREAM", "DIRECTV", WHITE, "#0B5FE0"),
                svc("Peacock Premium", "peacock", BLACK, WHITE),
                svc("Paramount+", "Paramount+", "#0064FF", WHITE),
                svc("Paramount+ Premium", "Paramount+", "#14171A", WHITE),
                svc("Philo", "philo", "#14171A", WHITE),
                svc("Prime Video", "prime video", "#1A242F", "#00A8E1"),
                svc("Shudder", "SHUDDER", "#1E2C3A", "#E5141E"),
                svc("Starz", "STARZ", BLACK, WHITE),
                svc("TVision", "TVISION", "#14171A", "#E20074"),
                svc("IndieFlix", "indieflix", "#E53333", WHITE),
                svc("YouTube Premium", "Premium", "#1E1E1E", WHITE),
                svc("Sundance Now", "SUNDANCE", "#1E2A44", WHITE),
                svc("Angel Guild", "ANGEL", "#1C2A22", "#E7C26B")
        );
    }

    private static List<StreamingService> tvEverywhere() {
        return Arrays.asList(
                svc("A&E", "A&E", "#0B5CB5", WHITE),
                svc("ABC", "abc", "#4A2207", WHITE),
                svc("Adult Swim", "[adult swim]", BLACK, WHITE),
                svc("AMC", "aMC", "#D9BD4A", "#1E1E1E"),
                svc("BBC America", "BBC AMERICA", "#1F4E5A", WHITE),
                svc("BET", "BET", BLACK, WHITE),
                svc("Bravo", "Bravo", "#12B8E0", "#1E2C3A"),
                svc("Cartoon Network", "CN", BLACK, WHITE),
                svc("Comedy Central", "COMEDY", "#3A3A3A", "#F2D13A"),
                svc("DisneyNOW", "DisneyNOW", "#C8102E", WHITE),
                svc("FXNOW", "FX", BLACK, WHITE),
                svc("FYI", "fyi,", "#146B55", WHITE),
                svc("Hallmark", "Hallmark", "#1A7BFF", WHITE),
                svc("History", "HISTORY", "#2A2220", WHITE),
                svc("IFC", "IFC", "#7FDDE0", WHITE),
                svc("Lifetime", "lifetime", "#E94B4B", WHITE),
                svc("MTV", "MTV", "#FFF200", BLACK),
                svc("NatGeo", "NATIONAL GEOGRAPHIC", BLACK, WHITE),
                svc("NBC", "NBC", "#2A2626", WHITE),
                svc("Science Channel", "SCI", "#4DA3E0", WHITE),
                svc("Sundance", "SUNDANCE TV", "#9A9A9A", WHITE),
                svc("Syfy", "SYFY", "#DDFF00", BLACK),
                svc("TBS", "tbs", "#FFD400", BLACK),
                svc("TLC", "TLC go", "#E61E2A", WHITE),
                svc("TNT", "TNT", "#7FCDE0", WHITE),
                svc("TruTV", "tru tv", "#1E1F6B", WHITE),
                svc("TVLand", "TV LAND", "#1B4A5E", WHITE),
                svc("USA", "usa", BLACK, WHITE),
                svc("VH1", "VH1", "#4B1466", WHITE),
                svc("Viceland", "VICE", BLACK, WHITE),
                svc("Magnolia Network", "MAGNOLIA", "#EFEBDD", "#2A2A2A"),
                svc("Food Network", "food", "#E03A3E", WHITE),
                svc("HGTV", "HGTV", "#20B5C9", WHITE),
                svc("TCM", "TCM", "#0B3A63", WHITE),
                svc("Travel Channel", "Trvl", "#3B0E2E", "#F5B21B")
        );
    }

    // endregion

    /** Builds a regular service with a flat badge colour (hex strings). */
    private static StreamingService svc(String name, String label, String bgHex, String fgHex) {
        String id = name.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "_");
        return new StreamingService(id, name, null, label,
                Color.parseColor(bgHex), Color.parseColor(fgHex), false);
    }
}
