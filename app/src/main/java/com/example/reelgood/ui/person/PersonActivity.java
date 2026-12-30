package com.example.reelgood.ui.person;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.PersonDetails;
import com.example.reelgood.data.remote.TmdbImages;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.DefaultPosterLookup;
import com.example.reelgood.ui.common.HorizontalSpaceDecoration;
import com.example.reelgood.ui.common.Images;
import com.example.reelgood.ui.common.Initials;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.Labels;
import com.example.reelgood.ui.common.PosterAdapter;
import com.example.reelgood.ui.language.AppLanguage;
import com.example.reelgood.ui.common.PosterMenu;
import com.example.reelgood.ui.common.ToolbarController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;

/** An actor's or director's page, opened from cast rows, search or Popular Actors. */
public class PersonActivity extends BaseActivity implements PosterAdapter.Listener {

    private static final String EXTRA_ID = "person_id";
    private static final String EXTRA_NAME = "person_name";
    private static final int BIO_LINES = 5;

    private boolean bioExpanded;

    @NonNull
    public static Intent intent(@NonNull Context context, int personId, @NonNull String name) {
        return new Intent(context, PersonActivity.class)
                .putExtra(EXTRA_ID, personId)
                .putExtra(EXTRA_NAME, name);
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        reopen(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_person);
        applySystemBarPadding(findViewById(R.id.person_root));

        String name = getIntent().getStringExtra(EXTRA_NAME);
        new ToolbarController(findViewById(R.id.person_toolbar))
                .setTitle(name != null ? name : "")
                .setNavigation(R.drawable.ic_back, R.string.action_back, v -> finish());
        ((TextView) findViewById(R.id.person_name)).setText(name);
        ((TextView) findViewById(R.id.person_initials)).setText(
                name != null ? Initials.of(name) : null);

        PersonViewModel viewModel = new ViewModelProvider(this).get(PersonViewModel.class);
        viewModel.init(getIntent().getIntExtra(EXTRA_ID, 0));
        findViewById(R.id.person_retry).setOnClickListener(v -> viewModel.load());

        viewModel.getPerson().observe(this, this::bind);
        viewModel.getFailed().observe(this, failed -> {
            boolean error = Boolean.TRUE.equals(failed);
            if (viewModel.getPerson().getValue() == null) {
                findViewById(R.id.person_progress).setVisibility(error ? View.GONE : View.VISIBLE);
                findViewById(R.id.person_error).setVisibility(error ? View.VISIBLE : View.GONE);
                findViewById(R.id.person_retry).setVisibility(error ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void bind(@NonNull PersonDetails person) {
        findViewById(R.id.person_status).setVisibility(View.GONE);
        ((TextView) findViewById(R.id.person_name)).setText(person.name);
        ((TextView) findViewById(R.id.person_initials)).setText(Initials.of(person.name));
        ImageView photo = findViewById(R.id.person_photo);
        Images.loadCircle(photo, TmdbImages.profile(person.profilePath,
                getResources().getDimensionPixelSize(R.dimen.person_photo_size)));

        TextView department = findViewById(R.id.person_department);
        department.setText(Labels.ofPerson(this, person.department));
        department.setVisibility(TextUtils.isEmpty(person.department) ? View.GONE : View.VISIBLE);

        TextView born = findViewById(R.id.person_born);
        String bornText = bornLine(person);
        born.setText(bornText);
        born.setVisibility(bornText == null ? View.GONE : View.VISIBLE);

        TextView bio = findViewById(R.id.person_bio);
        TextView toggle = findViewById(R.id.person_bio_toggle);
        bio.setText(person.biography);
        bio.setVisibility(TextUtils.isEmpty(person.biography) ? View.GONE : View.VISIBLE);
        bio.post(() -> {
            boolean longText = bio.getLayout() != null
                    && (bio.getLineCount() > BIO_LINES
                    || bio.getLayout().getEllipsisCount(bio.getLineCount() - 1) > 0);
            toggle.setVisibility(longText ? View.VISIBLE : View.GONE);
        });
        toggle.setOnClickListener(v -> {
            bioExpanded = !bioExpanded;
            bio.setMaxLines(bioExpanded ? Integer.MAX_VALUE : BIO_LINES);
            toggle.setText(bioExpanded ? R.string.person_read_less : R.string.person_read_more);
        });

        bindRail(R.id.person_known_for, R.string.person_known_for, person.knownFor);
        bindRail(R.id.person_movies, R.string.person_movies, person.movies);
        bindRail(R.id.person_shows, R.string.person_shows, person.shows);
    }

    @Nullable
    private String bornLine(PersonDetails person) {
        LocalDate birthday = EpisodeInfo.parseDate(person.birthday);
        LocalDate deathday = EpisodeInfo.parseDate(person.deathday);
        if (birthday == null) {
            return null;
        }
        DateTimeFormatter format = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(AppLanguage.locale(this));
        String born = TextUtils.isEmpty(person.placeOfBirth)
                ? getString(R.string.person_born, format.format(birthday))
                : getString(R.string.person_born_in, format.format(birthday), person.placeOfBirth);
        return deathday == null ? born
                : born + "\n" + getString(R.string.person_died, format.format(deathday));
    }

    private void bindRail(int railId, @StringRes int titleRes, List<MediaItem> items) {
        View rail = findViewById(railId);
        rail.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        if (items.isEmpty()) {
            return;
        }
        ((TextView) rail.findViewById(R.id.rail_title)).setText(titleRes);
        RecyclerView list = rail.findViewById(R.id.rail_list);
        if (list.getAdapter() == null) {
            list.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
            list.addItemDecoration(new HorizontalSpaceDecoration(
                    getResources().getDimensionPixelSize(R.dimen.poster_card_gap)));
            list.setAdapter(new PosterAdapter(DefaultPosterLookup.get(), this));
        }
        ((PosterAdapter) list.getAdapter()).submit(items);
    }

    @Override
    public void onPosterClick(@NonNull MediaItem item) {
        Navigator.details(this, item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull MediaItem item) {
        PosterMenu.show(anchor, item);
    }
}
