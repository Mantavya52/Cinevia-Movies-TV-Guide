package com.example.reelgood.ui.details;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.CreditPerson;
import com.example.reelgood.data.model.Genre;
import com.example.reelgood.data.model.LibraryEntry;
import com.example.reelgood.data.model.MediaCollection;
import com.example.reelgood.data.model.MediaDetails;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.SeasonSummary;
import com.example.reelgood.data.model.WatchOption;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.data.repository.TmdbQueries;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.CollectionAdapter;
import com.example.reelgood.ui.common.DefaultPosterLookup;
import com.example.reelgood.ui.common.HorizontalSpaceDecoration;
import com.example.reelgood.ui.common.ItemExtras;
import com.example.reelgood.ui.common.Labels;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.PersonRowAdapter;
import com.example.reelgood.ui.common.PosterAdapter;
import com.example.reelgood.ui.common.PosterMenu;
import com.example.reelgood.ui.common.Ratings;
import com.example.reelgood.ui.common.ServiceApps;
import com.example.reelgood.ui.common.ServiceBadges;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * A movie's or show's details (see {@code activity_details}). The poster-card data shows at
 * once; the rest fills in when TMDB answers. Actions are saved in the on-device library.
 */
public class DetailsActivity extends BaseActivity implements PosterAdapter.Listener {

    /** Rows of "Play On ..." shown before "All N Watch Options". */
    private static final int PLAY_ROWS = 3;

    private DetailsViewModel viewModel;

    private TextView title;
    private TextView tmdbRating;
    private View status;

    private View listAction;
    private View seenAction;
    private View rateAction;
    private View trailerAction;

    private PosterAdapter recommended;
    private PosterAdapter more;
    private CollectionAdapter related;
    private View relatedRail;
    private View recommendedRail;
    private View moreRail;
    /** Details shown on screen; rebuilt only when a new object arrives. */
    @Nullable
    private MediaDetails shown;

    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull MediaItem item) {
        Intent intent = new Intent(context, DetailsActivity.class);
        ItemExtras.put(intent, item);
        return intent;
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        reopen(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MediaItem item = ItemExtras.get(getIntent().getExtras());
        if (item == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_details);
        applySystemBarPadding(findViewById(R.id.details_root));

        viewModel = new ViewModelProvider(this).get(DetailsViewModel.class);
        viewModel.init(item);

        title = findViewById(R.id.details_title);
        tmdbRating = findViewById(R.id.details_rating);
        status = findViewById(R.id.details_status);

        findViewById(R.id.details_close).setOnClickListener(v -> finish());
        findViewById(R.id.details_share).setOnClickListener(v -> share());
        findViewById(R.id.details_retry).setOnClickListener(v -> viewModel.retry());
        findViewById(R.id.details_feedback).setOnClickListener(v -> Navigator.feedback(this));

        setUpActions(item.isTvShow());
        setUpRails();
        bindBasics(item);

        viewModel.getState().observe(this, this::render);
        viewModel.getRelatedPosters().observe(this, related::setPosters);
        viewModel.getEntry().observe(this, this::bindEntry);
        viewModel.getMoreOfGenre().observe(this, items -> {
            more.submit(items);
            moreRail.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }

    // region Setup

    private void setUpActions(boolean tv) {
        LinearLayout actions = findViewById(R.id.details_actions);
        listAction = addAction(actions, R.drawable.ic_plus,
                tv ? R.string.details_track : R.string.details_to_see, v -> {
                    if (viewModel.toggleListed()) {
                        askNotificationsOnce();
                    }
                });
        seenAction = addAction(actions, R.drawable.ic_check, R.string.details_seen,
                v -> viewModel.toggleSeen());
        rateAction = addAction(actions, R.drawable.ic_star, R.string.details_rate,
                v -> showRateDialog());
        trailerAction = addAction(actions, R.drawable.ic_play, R.string.details_trailer,
                v -> playTrailer());
    }

    private View addAction(LinearLayout parent, @DrawableRes int icon, @StringRes int label,
                           View.OnClickListener onClick) {
        View action = LayoutInflater.from(this).inflate(R.layout.item_details_action, parent, false);
        ((ImageView) action.findViewById(R.id.action_icon)).setImageResource(icon);
        ((TextView) action.findViewById(R.id.action_label)).setText(label);
        action.setOnClickListener(onClick);
        parent.addView(action);
        return action;
    }

    private void setUpRails() {
        relatedRail = findViewById(R.id.details_related);
        recommendedRail = findViewById(R.id.details_recommended);
        moreRail = findViewById(R.id.details_more);
        int posterGap = getResources().getDimensionPixelSize(R.dimen.poster_card_gap);

        related = new CollectionAdapter(collection -> Navigator.collection(this, collection));
        setUpRail(relatedRail, R.string.details_related, related,
                getResources().getDimensionPixelSize(R.dimen.collection_card_gap));
        recommended = new PosterAdapter(DefaultPosterLookup.get(), this);
        setUpRail(recommendedRail, R.string.details_people_watched, recommended, posterGap);
        more = new PosterAdapter(DefaultPosterLookup.get(), this);
        setUpRail(moreRail, 0, more, posterGap);
    }

    private void setUpRail(View rail, @StringRes int titleRes,
                           RecyclerView.Adapter<?> adapter, int gap) {
        if (titleRes != 0) {
            ((TextView) rail.findViewById(R.id.rail_title)).setText(titleRes);
        }
        RecyclerView list = rail.findViewById(R.id.rail_list);
        list.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        list.addItemDecoration(new HorizontalSpaceDecoration(gap));
        if (adapter == related) {
            list.setItemAnimator(null); // Posters fade in by themselves.
        }
        list.setAdapter(adapter);
    }

    // endregion

    // region Binding

    private void render(@NonNull DetailsViewModel.State state) {
        boolean loaded = state.details != null;
        status.setVisibility(loaded ? View.GONE : View.VISIBLE);
        findViewById(R.id.details_progress).setVisibility(state.failed || loaded
                ? View.GONE : View.VISIBLE);
        findViewById(R.id.details_error).setVisibility(state.failed ? View.VISIBLE : View.GONE);
        findViewById(R.id.details_retry).setVisibility(state.failed ? View.VISIBLE : View.GONE);
        if (state.details != null && state.details != shown) {
            shown = state.details;
            bindDetails(state.details);
        }
        setDetailsVisible(loaded);
    }

    /** Hides everything below the title block until the details arrive. */
    private void setDetailsVisible(boolean visible) {
        int[] ids = {R.id.details_actions, R.id.details_play, R.id.details_feedback_prompt,
                R.id.details_feedback};
        for (int id : ids) {
            findViewById(id).setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private void bindBasics(MediaItem item) {
        title.setText(item.getTitle());
        String value = Ratings.of(item.getScore());
        tmdbRating.setText(value != null ? value : getString(R.string.poster_no_rating));
        TextView year = findViewById(R.id.details_year);
        year.setText(item.getYear() != null ? String.valueOf(item.getYear()) : null);
    }

    private void bindDetails(@NonNull MediaDetails details) {
        MediaItem item = details.item;
        bindBasics(item);

        TextView cert = findViewById(R.id.details_cert);
        cert.setText(details.certification);
        cert.setVisibility(TextUtils.isEmpty(details.certification) ? View.GONE : View.VISIBLE);

        List<String> genreNames = new ArrayList<>();
        for (Genre genre : details.genres) {
            genreNames.add(Labels.of(this, genre.name));
        }
        ((TextView) findViewById(R.id.details_genres)).setText(TextUtils.join(", ", genreNames));

        ((TextView) findViewById(R.id.details_year)).setText(yearAndLength(details));
        TextView overview = findViewById(R.id.details_overview);
        overview.setText(details.overview);
        overview.setVisibility(TextUtils.isEmpty(details.overview) ? View.GONE : View.VISIBLE);

        trailerAction.setAlpha(details.trailerKey == null ? 0.4f : 1f);
        bindWatchOptions(details);
        bindSeasons(details);
        bindRails(details);
        bindCredits(details.credits);
    }

    @NonNull
    private String yearAndLength(MediaDetails details) {
        List<String> parts = new ArrayList<>();
        if (details.item.getYear() != null) {
            parts.add(String.valueOf(details.item.getYear()));
        }
        if (details.seasonCount != null && details.seasonCount > 0) {
            parts.add(getResources().getQuantityString(R.plurals.details_seasons,
                    details.seasonCount, details.seasonCount));
        } else if (details.runtimeMinutes != null && details.runtimeMinutes > 0) {
            int hours = details.runtimeMinutes / 60;
            int minutes = details.runtimeMinutes % 60;
            if (hours == 0) {
                parts.add(getString(R.string.details_runtime_m, minutes));
            } else if (minutes == 0) {
                parts.add(getString(R.string.details_runtime_h, hours));
            } else {
                parts.add(getString(R.string.details_runtime_hm, hours, minutes));
            }
        }
        return TextUtils.join("    ", parts);
    }

    private void bindWatchOptions(MediaDetails details) {
        LinearLayout play = findViewById(R.id.details_play);
        play.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int count = Math.min(PLAY_ROWS, details.watchOptions.size());
        for (int i = 0; i < count; i++) {
            WatchOption option = details.watchOptions.get(i);
            View row = inflater.inflate(R.layout.item_play_row, play, false);
            ServiceBadges.apply(row.findViewById(R.id.play_logo), option.service,
                    R.drawable.bg_logo_badge);
            ((TextView) row.findViewById(R.id.play_title))
                    .setText(getString(R.string.details_play_on, option.service.getName()));
            ((TextView) row.findViewById(R.id.play_offer)).setText(option.getLabelRes());
            row.setOnClickListener(v -> ServiceApps.play(this, option.service, details.watchLink));
            play.addView(row);
        }

        TextView allOptions = findViewById(R.id.details_all_options);
        boolean hasMore = details.watchOptions.size() > PLAY_ROWS;
        allOptions.setVisibility(hasMore ? View.VISIBLE : View.GONE);
        allOptions.setText(getResources().getQuantityString(R.plurals.details_all_options,
                details.watchOptions.size(), details.watchOptions.size()));
        allOptions.setOnClickListener(v -> {
            if (getSupportFragmentManager().findFragmentByTag(AllOptionsSheet.TAG) == null) {
                new AllOptionsSheet().show(getSupportFragmentManager(), AllOptionsSheet.TAG);
            }
        });

        TextView notStreaming = findViewById(R.id.details_not_streaming);
        boolean none = details.watchOptions.isEmpty();
        notStreaming.setVisibility(none ? View.VISIBLE : View.GONE);
        notStreaming.setText(getString(R.string.details_not_streaming,
                Labels.of(this, SelectionRepository.getInstance().getCountry().getName())));
        findViewById(R.id.details_streaming_credit).setVisibility(none ? View.GONE : View.VISIBLE);
    }

    private void bindSeasons(MediaDetails details) {
        LinearLayout seasons = findViewById(R.id.details_seasons);
        seasons.removeAllViews();
        boolean any = details.item.isTvShow() && !details.seasons.isEmpty();
        findViewById(R.id.details_seasons_title).setVisibility(any ? View.VISIBLE : View.GONE);
        if (!any) {
            return;
        }
        LayoutInflater inflater = LayoutInflater.from(this);
        for (SeasonSummary season : details.seasons) {
            View row = inflater.inflate(R.layout.item_season_row, seasons, false);
            row.setTag(season);
            row.setOnClickListener(v -> startActivity(
                    EpisodesActivity.intent(this, details.item, season.number)));
            seasons.addView(row);
        }
        bindSeasonProgress(viewModel.getEntry().getValue());
    }

    /** Season names and "N episodes · M seen", refreshed when episodes are marked. */
    private void bindSeasonProgress(@Nullable LibraryEntry entry) {
        LinearLayout seasons = findViewById(R.id.details_seasons);
        for (int i = 0; i < seasons.getChildCount(); i++) {
            View row = seasons.getChildAt(i);
            SeasonSummary season = (SeasonSummary) row.getTag();
            int seen = entry != null
                    ? Math.min(entry.getWatchedCount(season.number), season.episodeCount) : 0;
            ((TextView) row.findViewById(R.id.season_title)).setText(
                    TextUtils.isEmpty(season.name)
                            ? getString(R.string.details_season_name, season.number)
                            : season.name);
            ((TextView) row.findViewById(R.id.season_meta)).setText(
                    getResources().getQuantityString(R.plurals.details_season_meta,
                            season.episodeCount, season.episodeCount, seen));
        }
    }

    private void bindRails(MediaDetails details) {
        List<MediaCollection> cards = new ArrayList<>();
        for (Genre genre : details.genres) {
            MediaCollection card = TmdbQueries.genreCard(details.item.isTvShow(), genre);
            if (card != null && !cards.contains(card)) {
                cards.add(card);
            }
        }
        related.submit(cards);
        viewModel.loadRelatedPosters(cards);
        relatedRail.setVisibility(cards.isEmpty() ? View.GONE : View.VISIBLE);

        recommended.submit(details.recommendations);
        recommendedRail.setVisibility(details.recommendations.isEmpty() ? View.GONE : View.VISIBLE);

        if (!details.genres.isEmpty()) {
            String genre = Labels.of(this, details.genres.get(0).name);
            ((TextView) moreRail.findViewById(R.id.rail_title)).setText(details.item.isTvShow()
                    ? getString(R.string.details_more_shows, genre)
                    : getString(R.string.details_more_movies, genre));
        }
    }

    private void bindCredits(List<CreditPerson> credits) {
        ViewGroup cast = findViewById(R.id.details_cast);
        cast.removeAllViews();
        findViewById(R.id.details_cast_title).setVisibility(credits.isEmpty()
                ? View.GONE : View.VISIBLE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (CreditPerson person : credits) {
            View row = inflater.inflate(R.layout.item_person_row, cast, false);
            new PersonRowAdapter.PersonRowHolder(row).bind(person);
            row.setOnClickListener(v -> Navigator.person(this, person.personId, person.name));
            cast.addView(row);
        }
    }

    private void bindEntry(@Nullable LibraryEntry entry) {
        MediaItem item = viewModel.getItem();
        boolean tv = item != null && item.isTvShow();
        boolean listed = entry != null && (tv ? entry.isTracked() : entry.isToSee());
        listAction.setActivated(listed);
        ((ImageView) listAction.findViewById(R.id.action_icon))
                .setImageResource(listed ? R.drawable.ic_check : R.drawable.ic_plus);
        ((TextView) listAction.findViewById(R.id.action_label)).setText(tv
                ? (listed ? R.string.details_tracking : R.string.details_track)
                : R.string.details_to_see);

        seenAction.setActivated(entry != null && entry.isSeen());

        int rating = entry == null ? 0 : entry.getRating();
        rateAction.setActivated(rating > 0);
        ((TextView) rateAction.findViewById(R.id.action_label)).setText(rating > 0
                ? getString(R.string.details_rated, rating) : getString(R.string.details_rate));

        bindSeasonProgress(entry);
    }

    // endregion

    // region Actions

    private void showRateDialog() {
        MediaItem item = viewModel.getItem();
        if (item == null) {
            return;
        }
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_rate, null, false);
        RatingBar stars = view.findViewById(R.id.rate_stars);
        stars.setRating(viewModel.getRating());
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.rate_title, item.getTitle()))
                .setView(view)
                .setPositiveButton(R.string.action_save,
                        (dialog, which) -> viewModel.rate(Math.round(stars.getRating())))
                .setNeutralButton(R.string.action_clear, (dialog, which) -> viewModel.rate(0))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void playTrailer() {
        String key = shown != null ? shown.trailerKey : null;
        if (key == null) {
            Toast.makeText(this, R.string.details_no_trailer, Toast.LENGTH_SHORT).show();
            return;
        }
        Navigator.trailer(this, key);
    }

    private void share() {
        MediaItem item = viewModel.getItem();
        if (item == null) {
            return;
        }
        String link = shown != null && shown.watchLink != null ? shown.watchLink
                : "https://www.themoviedb.org/" + (item.isTvShow() ? "tv/" : "movie/")
                + item.getTmdbId();
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, item.getTitle(), link));
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    @Override
    public void onPosterClick(@NonNull MediaItem item) {
        Navigator.details(this, item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull MediaItem item) {
        PosterMenu.show(anchor, item);
    }

    // endregion
}
