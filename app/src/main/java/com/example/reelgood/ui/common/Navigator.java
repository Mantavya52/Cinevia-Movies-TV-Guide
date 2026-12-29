package com.example.reelgood.ui.common;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;

import com.example.reelgood.R;
import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.data.repository.TmdbQueries;
import com.example.reelgood.ui.base.NavActivity;
import com.example.reelgood.ui.browse.BrowseActivity;
import com.example.reelgood.ui.country.SelectCountryActivity;
import com.example.reelgood.ui.details.DetailsActivity;
import com.example.reelgood.ui.feedback.FeedbackActivity;
import com.example.reelgood.ui.language.SelectLanguageActivity;
import com.example.reelgood.ui.main.MainActivity;
import com.example.reelgood.ui.main.MainTab;
import com.example.reelgood.ui.party.SearchPartyActivity;
import com.example.reelgood.ui.person.PersonActivity;
import com.example.reelgood.ui.roulette.RouletteActivity;
import com.example.reelgood.ui.search.SearchActivity;
import com.example.reelgood.ui.services.SelectServicesActivity;
import com.example.reelgood.ui.trailer.TrailerActivity;

import java.util.Objects;

/** One place that opens every screen, so taps behave the same wherever they happen. */
public final class Navigator {

    private Navigator() {
    }

    public static void details(@NonNull Context context, @NonNull MediaItem item) {
        context.startActivity(DetailsActivity.intent(context, item));
    }

    public static void person(@NonNull Context context, int personId, @NonNull String name) {
        context.startActivity(PersonActivity.intent(context, personId, name));
    }

    public static void browse(@NonNull Context context, @NonNull BrowseQuery query,
                              @NonNull String title) {
        context.startActivity(withTab(context,
                BrowseActivity.intent(context, query, title)));
    }

    /** A genre card or a Featured Collection. */
    public static void collection(@NonNull Context context, @NonNull MediaCollection collection) {
        String region = SelectionRepository.getInstance().getRegion();
        browse(context, TmdbQueries.forCollection(collection, region),
                Labels.of(context, collection.getName()));
    }

    public static void trackedTv(@NonNull Context context) {
        context.startActivity(withTab(context, BrowseActivity.trackedIntent(context)));
    }

    public static void search(@NonNull Context context) {
        context.startActivity(new Intent(context, SearchActivity.class));
    }

    public static void roulette(@NonNull Context context) {
        context.startActivity(withTab(context, new Intent(context, RouletteActivity.class)));
    }

    public static void searchParty(@NonNull Context context) {
        context.startActivity(withTab(context, new Intent(context, SearchPartyActivity.class)));
    }

    public static void feedback(@NonNull Context context) {
        context.startActivity(new Intent(context, FeedbackActivity.class));
    }

    public static void editServices(@NonNull Context context) {
        context.startActivity(SelectServicesActivity.editIntent(context));
    }

    public static void editCountry(@NonNull Context context) {
        context.startActivity(SelectCountryActivity.editIntent(context));
    }

    public static void language(@NonNull Context context) {
        context.startActivity(new Intent(context, SelectLanguageActivity.class));
    }

    /** Back to the home screen on {@code tab}, closing the screens opened on top of it. */
    public static void tab(@NonNull Context context, @NonNull MainTab tab) {
        context.startActivity(MainActivity.intent(context, tab));
    }

    /** Plays a YouTube trailer full screen inside the app. */
    public static void trailer(@NonNull Context context, @NonNull String youtubeKey) {
        context.startActivity(TrailerActivity.intent(context, youtubeKey));
    }

    /** Shows a web page on top of the app, in its colours; Back returns to the same screen. */
    public static void webPage(@NonNull Context context, @NonNull String url,
                               @NonNull String what) {
        String browser = CustomTabsClient.getPackageName(context, null);
        if (browser == null) {
            openUrl(context, url, what);
            return;
        }
        int background = ContextCompat.getColor(context, R.color.rg_background);
        CustomTabsIntent page = new CustomTabsIntent.Builder()
                .setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)
                .setDefaultColorSchemeParams(new CustomTabColorSchemeParams.Builder()
                        .setToolbarColor(background)
                        .setNavigationBarColor(background)
                        .build())
                .setShowTitle(true)
                .setCloseButtonIcon(backIcon(context))
                .build();
        page.intent.setPackage(browser);
        try {
            page.launchUrl(context, Uri.parse(url));
        } catch (ActivityNotFoundException e) {
            openUrl(context, url, what);
        }
    }

    /** The back arrow as a bitmap, the only form the browser accepts for its close button. */
    @NonNull
    private static Bitmap backIcon(@NonNull Context context) {
        Drawable icon = Objects.requireNonNull(
                AppCompatResources.getDrawable(context, R.drawable.ic_back));
        Bitmap bitmap = Bitmap.createBitmap(icon.getIntrinsicWidth(), icon.getIntrinsicHeight(),
                Bitmap.Config.ARGB_8888);
        icon.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight());
        icon.draw(new Canvas(bitmap));
        return bitmap;
    }

    /** Opens a web page or app link; shows a short message when nothing can open it. */
    public static void openUrl(@NonNull Context context, @NonNull String url,
                               @NonNull String what) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, context.getString(R.string.details_cant_open, what),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /** Screens opened from a tab keep that tab selected in their bottom bar. */
    private static Intent withTab(@NonNull Context context, @NonNull Intent intent) {
        NavHost host = findHost(context);
        intent.putExtra(NavActivity.EXTRA_NAV_TAB,
                (host != null ? host.getNavTab() : MainTab.DISCOVER).name());
        return intent;
    }

    @Nullable
    private static NavHost findHost(@NonNull Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof NavHost) {
                return (NavHost) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }
}
