package com.example.reelgood.ui.common;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.StreamingService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * "Play On ...": opens the service's app when it's installed (packages are listed under
 * {@code <queries>} in the manifest). TMDB has no deep links to titles, so otherwise the
 * title's TMDB watch page opens inside the app, which links out to every service.
 * Also finds which services' apps are installed ("Add All Your Installed Services").
 */
public final class ServiceApps {

    /** Lower-case name fragment -> app package. Checked in order. */
    private static final Map<String, String> PACKAGES = new LinkedHashMap<>();
    /** More apps, used only to find installed services; "Play On" doesn't open these. */
    private static final Map<String, String> MORE_PACKAGES = new LinkedHashMap<>();

    static {
        PACKAGES.put("netflix", "com.netflix.mediaclient");
        PACKAGES.put("prime video", "com.amazon.avod.thirdpartyclient");
        PACKAGES.put("hulu", "com.hulu.plus");
        PACKAGES.put("disney", "com.disney.disneyplus");
        PACKAGES.put("hbo", "com.wbd.stream");
        PACKAGES.put("peacock", "com.peacocktv.peacockandroid");
        PACKAGES.put("paramount", "com.cbs.app");
        PACKAGES.put("tubi", "com.tubitv");
        PACKAGES.put("pluto", "tv.pluto.android");
        PACKAGES.put("plex", "com.plexapp.android");
        PACKAGES.put("youtube", "com.google.android.youtube");
        PACKAGES.put("crunchyroll", "com.crunchyroll.crunchyroid");
        PACKAGES.put("philo", "com.philo.philo.google");
        PACKAGES.put("sling", "com.sling");
        PACKAGES.put("kanopy", "com.kanopy");
        PACKAGES.put("roku", "com.roku.trc");

        MORE_PACKAGES.put("apple tv", "com.apple.atve.androidtv.appletv");
        MORE_PACKAGES.put("discovery+", "com.discovery.discoveryplus.mobile");
        MORE_PACKAGES.put("amc+", "com.amcplus.amcfullepisodes");
        MORE_PACKAGES.put("starz", "com.bydeluxe.d3.android.program.starz");
        MORE_PACKAGES.put("fubo", "tv.fubo.mobile");
        MORE_PACKAGES.put("fox one", "com.fox.foxone");
        MORE_PACKAGES.put("acorntv", "com.acorn.tv");
        MORE_PACKAGES.put("britbox", "com.britbox.us");
        MORE_PACKAGES.put("criterion", "com.criterionchannel");
        MORE_PACKAGES.put("mgm+", "com.epix.epix.now");
        MORE_PACKAGES.put("hoopla", "com.hoopladigital.android");
        MORE_PACKAGES.put("mubi", "com.mubi");
        MORE_PACKAGES.put("shudder", "com.dramafever.shudder");
        MORE_PACKAGES.put("fandango", "air.com.vudu.air.DownloaderTablet");
        MORE_PACKAGES.put("roku", "com.roku.web.trc");
        MORE_PACKAGES.put("pbs", "com.pbs.video");
        MORE_PACKAGES.put("the cw", "com.cw.fullepisodes.android");
    }

    private ServiceApps() {
    }

    public static void play(@NonNull Context context, @NonNull StreamingService service,
                            @Nullable String watchLink) {
        String packageName = packageFor(PACKAGES, service.getName());
        if (packageName != null) {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) {
                context.startActivity(launch);
                return;
            }
        }
        if (watchLink != null) {
            Navigator.webPage(context, watchLink, service.getName());
        }
    }

    /**
     * The services whose app is on this phone. Several services can share one app (Netflix and
     * "Netflix with Ads"); only the first one listed is returned, since the plan is unknown.
     */
    @NonNull
    public static List<StreamingService> installed(@NonNull Context context,
                                                   @NonNull List<StreamingService> services) {
        List<StreamingService> found = new ArrayList<>();
        Set<String> usedPackages = new HashSet<>();
        for (StreamingService service : services) {
            String name = service.getName();
            if (isNewlyFound(context, packageFor(PACKAGES, name), usedPackages)
                    || isNewlyFound(context, packageFor(MORE_PACKAGES, name), usedPackages)) {
                found.add(service);
            }
        }
        return found;
    }

    private static boolean isNewlyFound(Context context, @Nullable String packageName,
                                        Set<String> usedPackages) {
        return packageName != null
                && context.getPackageManager().getLaunchIntentForPackage(packageName) != null
                && usedPackages.add(packageName);
    }

    @Nullable
    private static String packageFor(Map<String, String> packages, @NonNull String serviceName) {
        String name = serviceName.toLowerCase(Locale.US);
        if (name.equals("max") && packages == PACKAGES) {
            return "com.wbd.stream";
        }
        for (Map.Entry<String, String> entry : packages.entrySet()) {
            if (name.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
