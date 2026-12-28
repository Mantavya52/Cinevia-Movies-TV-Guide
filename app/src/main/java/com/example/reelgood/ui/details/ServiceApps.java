package com.example.reelgood.ui.details;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.ui.common.Navigator;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * "Play On ...": opens the service's app when it's installed (packages are listed under
 * {@code <queries>} in the manifest). TMDB has no deep links to titles, so otherwise the
 * title's TMDB watch page opens, which links out to every service.
 */
final class ServiceApps {

    /** Lower-case name fragment -> app package. Checked in order. */
    private static final Map<String, String> PACKAGES = new LinkedHashMap<>();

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
    }

    private ServiceApps() {
    }

    static void play(@NonNull Context context, @NonNull StreamingService service,
                     @Nullable String watchLink) {
        String packageName = packageFor(service.getName());
        if (packageName != null) {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) {
                context.startActivity(launch);
                return;
            }
        }
        if (watchLink != null) {
            Navigator.openUrl(context, watchLink, service.getName());
        }
    }

    @Nullable
    private static String packageFor(@NonNull String serviceName) {
        String name = serviceName.toLowerCase(Locale.US);
        if (name.equals("max")) {
            return "com.wbd.stream";
        }
        for (Map.Entry<String, String> entry : PACKAGES.entrySet()) {
            if (name.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
