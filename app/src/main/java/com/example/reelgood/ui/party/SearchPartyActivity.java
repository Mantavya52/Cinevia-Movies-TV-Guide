package com.example.reelgood.ui.party;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.BrowseQuery;
import com.example.reelgood.data.model.FilterState;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.data.model.SortOption;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.remote.TmdbImages;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.ui.base.NavActivity;
import com.example.reelgood.ui.common.DefaultPosterLookup;
import com.example.reelgood.ui.common.FilterPanelController;
import com.example.reelgood.ui.common.GridSpacingDecoration;
import com.example.reelgood.ui.common.Images;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.Ratings;
import com.example.reelgood.ui.common.PosterAdapter;
import com.example.reelgood.ui.common.PosterMenu;
import com.example.reelgood.ui.common.ServiceBadges;
import com.example.reelgood.ui.common.SortPanelController;
import com.example.reelgood.ui.common.TabBarController;
import com.example.reelgood.ui.common.ToolbarController;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Search Party, "pass the phone" style: friends are added by name, then each takes a turn
 * swiping the same cards. Titles everyone liked show under Matches.
 */
public class SearchPartyActivity extends NavActivity implements PosterAdapter.Listener {

    private static final int TAB_MATCHES = 1;
    /** Drag past this share of the card's width to vote. */
    private static final float SWIPE_THRESHOLD = 0.3f;
    private static final float MAX_ROTATION = 12f;

    private SearchPartyViewModel viewModel;
    private TabBarController tabs;
    private SortPanelController sortPanel;
    private FilterPanelController filterPanel;
    private View sortFilterButton;
    private View swipePage;
    private View matchesPage;
    private View card;
    private boolean cardLeaving;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_party);
        applySystemBarPadding(findViewById(R.id.party_root));
        setUpBottomNav(findViewById(R.id.party_bottom_nav));
        new ToolbarController(findViewById(R.id.party_toolbar))
                .setTitle(R.string.party_title)
                .setNavigation(R.drawable.ic_back, R.string.action_back, v -> finish());

        viewModel = new ViewModelProvider(this).get(SearchPartyViewModel.class);
        viewModel.init(getString(R.string.party_you));

        swipePage = findViewById(R.id.party_swipe_page);
        matchesPage = findViewById(R.id.party_matches_page);
        card = findViewById(R.id.party_card);

        findViewById(R.id.party_invite).setOnClickListener(v -> showPlayersDialog());
        findViewById(R.id.party_chips).setOnClickListener(v -> Navigator.editServices(this));
        setUpPanels();

        tabs = new TabBarController(findViewById(R.id.party_tabs), R.string.party_tab_swipe,
                R.string.party_tab_matches, this::showTab);
        tabs.select(0, false);
        showTab(0);

        setUpSwiping();
        setUpMatches();

        SelectionRepository.getInstance().getVersion().observe(this, version -> bindChips());
        viewModel.getPlayers().observe(this, this::bindPlayers);
        viewModel.getRound().observe(this, this::renderRound);
        viewModel.getNewMatch().observe(this, match -> {
            if (match != null) {
                Toast.makeText(this, getString(R.string.party_match_toast, match.getTitle()),
                        Toast.LENGTH_SHORT).show();
                viewModel.matchShown();
            }
        });
    }

    private void showTab(int index) {
        swipePage.setVisibility(index == TAB_MATCHES ? View.GONE : View.VISIBLE);
        matchesPage.setVisibility(index == TAB_MATCHES ? View.VISIBLE : View.GONE);
    }

    // ---- Settings ----

    private void bindChips() {
        LinearLayout chips = findViewById(R.id.party_chips);
        chips.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<StreamingService> services = SelectionRepository.getInstance().getServices();
        for (StreamingService service : services) {
            TextView chip = (TextView) inflater.inflate(R.layout.item_service_chip, chips, false);
            ServiceBadges.apply(chip, service, R.drawable.bg_logo_badge);
            chip.setContentDescription(service.getName());
            chips.addView(chip);
        }
        findViewById(R.id.party_chips_scroll)
                .setVisibility(services.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void bindPlayers(@Nullable List<String> names) {
        TextView players = findViewById(R.id.party_players);
        if (names == null || names.size() < 2) {
            players.setVisibility(View.GONE);
            return;
        }
        players.setVisibility(View.VISIBLE);
        players.setText(TextUtils.join(", ", names));
    }

    /** "Sort & Filter" opens both panels; closing either closes both. */
    private void setUpPanels() {
        sortFilterButton = findViewById(R.id.party_sort_filter);
        sortPanel = new SortPanelController(findViewById(R.id.party_sort_panel),
                new SortPanelController.Listener() {
                    @Override
                    public void onSortChosen(@NonNull SortOption option) {
                        sortPanel.select(option);
                        viewModel.setSort(option);
                    }

                    @Override
                    public void onSortPanelShown(boolean shown) {
                        if (!shown) {
                            closePanels();
                        }
                    }
                });
        filterPanel = new FilterPanelController(findViewById(R.id.party_filter_panel), true,
                new FilterPanelController.Listener() {
                    @Override
                    public void onFiltersSet(@NonNull FilterState filters,
                                             @Nullable BrowseQuery.Scope scope) {
                        viewModel.setFilters(filters,
                                scope != null ? scope : BrowseQuery.Scope.BOTH);
                    }

                    @Override
                    public void onFilterPanelShown(boolean shown) {
                        if (!shown) {
                            closePanels();
                        }
                    }
                });
        sortPanel.select(viewModel.getSort());
        sortFilterButton.setOnClickListener(v -> {
            sortFilterButton.setVisibility(View.GONE);
            sortPanel.select(viewModel.getSort());
            filterPanel.bind(viewModel.getFilters(), viewModel.getScope());
            sortPanel.show(true);
            filterPanel.show(true);
        });
    }

    private void closePanels() {
        sortPanel.show(false);
        filterPanel.show(false);
        sortFilterButton.setVisibility(View.VISIBLE);
    }

    /** Add or remove players; any change starts a new round. */
    @SuppressLint("InflateParams") // A dialog view has no parent yet.
    private void showPlayersDialog() {
        List<String> names = new ArrayList<>();
        List<String> current = viewModel.getPlayers().getValue();
        if (current != null) {
            names.addAll(current);
        }
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_players, null);
        LinearLayout list = content.findViewById(R.id.players_list);
        EditText field = content.findViewById(R.id.players_name);
        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            list.removeAllViews();
            for (int i = 0; i < names.size(); i++) {
                View row = LayoutInflater.from(this).inflate(R.layout.item_player_row, list, false);
                ((TextView) row.findViewById(R.id.player_name)).setText(names.get(i));
                View remove = row.findViewById(R.id.player_remove);
                int index = i;
                remove.setContentDescription(getString(R.string.cd_remove_player, names.get(i)));
                // The phone's owner always plays.
                remove.setVisibility(i == 0 ? View.INVISIBLE : View.VISIBLE);
                remove.setOnClickListener(v -> {
                    names.remove(index);
                    render[0].run();
                });
                list.addView(row);
            }
        };
        render[0].run();
        Runnable add = () -> {
            String name = field.getText().toString().trim();
            if (!name.isEmpty() && !names.contains(name)) {
                names.add(name);
                render[0].run();
            }
            field.setText(null);
        };
        content.findViewById(R.id.players_add).setOnClickListener(v -> add.run());
        field.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                add.run();
                return true;
            }
            return false;
        });
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.party_players_title)
                .setView(content)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_done, (dialog, which) -> {
                    add.run();
                    viewModel.setPlayers(names);
                    tabs.select(0, true);
                    showTab(0);
                })
                .show();
    }

    // ---- Swiping ----

    private void setUpSwiping() {
        findViewById(R.id.party_message_button).setOnClickListener(v -> {
            SearchPartyViewModel.Round round = viewModel.getRound().getValue();
            if (round != null && round.phase == SearchPartyViewModel.Phase.DONE) {
                tabs.select(TAB_MATCHES, true);
                showTab(TAB_MATCHES);
            } else {
                viewModel.start();
            }
        });
        findViewById(R.id.party_message_second_button)
                .setOnClickListener(v -> viewModel.resetRound());
        findViewById(R.id.party_status_retry).setOnClickListener(v -> viewModel.start());
        findViewById(R.id.party_like).setOnClickListener(v -> flingCard(true));
        findViewById(R.id.party_dislike).setOnClickListener(v -> flingCard(false));
        card.setOnClickListener(v -> {
            SearchPartyViewModel.Round round = viewModel.getRound().getValue();
            if (round != null && round.current != null) {
                Navigator.details(this, round.current);
            }
        });
        card.setOnTouchListener(new CardDragListener());
    }

    private void renderRound(@Nullable SearchPartyViewModel.Round round) {
        if (round == null) {
            return;
        }
        View message = findViewById(R.id.party_message_card);
        View swipeArea = findViewById(R.id.party_swipe_area);
        View status = findViewById(R.id.party_status);
        TextView text = findViewById(R.id.party_message_text);
        TextView bold = findViewById(R.id.party_message_bold);
        TextView button = findViewById(R.id.party_message_button);
        View secondButton = findViewById(R.id.party_message_second_button);
        List<String> names = viewModel.getPlayers().getValue();
        String playerName = names != null && round.player < names.size()
                ? names.get(round.player) : getString(R.string.party_you);

        message.setVisibility(View.GONE);
        swipeArea.setVisibility(View.GONE);
        status.setVisibility(View.GONE);
        secondButton.setVisibility(View.GONE);
        switch (round.phase) {
            case INTRO:
                message.setVisibility(View.VISIBLE);
                text.setText(R.string.party_intro);
                bold.setText(R.string.party_intro_bold);
                button.setText(R.string.party_start);
                break;
            case PASS:
                message.setVisibility(View.VISIBLE);
                text.setText(getString(R.string.party_pass_body, playerName));
                bold.setText(getString(R.string.party_pass_title, playerName));
                button.setText(R.string.party_start);
                break;
            case DONE:
                message.setVisibility(View.VISIBLE);
                text.setText(R.string.party_done_body);
                bold.setText(R.string.party_done_title);
                button.setText(R.string.party_see_matches);
                secondButton.setVisibility(View.VISIBLE);
                break;
            case LOADING:
            case EMPTY:
            case FAILED:
                status.setVisibility(View.VISIBLE);
                boolean loading = round.phase == SearchPartyViewModel.Phase.LOADING;
                findViewById(R.id.party_status_progress)
                        .setVisibility(loading ? View.VISIBLE : View.GONE);
                TextView statusText = findViewById(R.id.party_status_text);
                statusText.setVisibility(loading ? View.GONE : View.VISIBLE);
                statusText.setText(round.phase == SearchPartyViewModel.Phase.EMPTY
                        ? R.string.party_deck_empty : R.string.error_load);
                findViewById(R.id.party_status_retry).setVisibility(
                        round.phase == SearchPartyViewModel.Phase.FAILED
                                ? View.VISIBLE : View.GONE);
                break;
            case SWIPING:
            default:
                swipeArea.setVisibility(View.VISIBLE);
                ((TextView) findViewById(R.id.party_turn))
                        .setText(getString(R.string.party_now_swiping, playerName));
                ((TextView) findViewById(R.id.party_progress)).setText(getString(
                        R.string.party_progress, round.card + 1, round.deckSize));
                if (round.current != null) {
                    bindCard(round.current);
                }
                break;
        }
    }

    private void bindCard(@NonNull MediaItem item) {
        ImageView poster = findViewById(R.id.party_card_poster);
        poster.setClipToOutline(true);
        Images.load(poster, TmdbImages.poster(item.getPosterPath(),
                getResources().getDimensionPixelSize(R.dimen.swipe_card_width)));
        ((TextView) findViewById(R.id.party_card_title)).setText(item.getTitle());
        List<String> meta = new ArrayList<>();
        meta.add(getString(item.isTvShow() ? R.string.filter_type_tv : R.string.filter_type_movies));
        if (item.getYear() != null) {
            meta.add(String.valueOf(item.getYear()));
        }
        String rating = Ratings.of(item.getScore());
        if (rating != null) {
            meta.add(getString(R.string.rating_meta, rating));
        }
        ((TextView) findViewById(R.id.party_card_meta)).setText(String.join(" · ", meta));
        card.setContentDescription(item.getTitle());
        // Bring the next card in from the centre.
        card.animate().cancel();
        card.setTranslationX(0f);
        card.setRotation(0f);
        card.setAlpha(0f);
        card.setScaleX(0.94f);
        card.setScaleY(0.94f);
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180L).start();
        cardLeaving = false;
    }

    /** Throws the card off one side, then records the vote. */
    private void flingCard(boolean like) {
        if (cardLeaving) {
            return;
        }
        cardLeaving = true;
        float distance = ((View) card.getParent()).getWidth() + card.getWidth();
        card.animate()
                .translationX(like ? distance : -distance)
                .rotation(like ? MAX_ROTATION : -MAX_ROTATION)
                .alpha(0f)
                .setDuration(220L)
                .withEndAction(() -> viewModel.vote(like))
                .start();
    }

    /** Drag the card sideways; let go past the threshold to vote, else it springs back. */
    private final class CardDragListener implements View.OnTouchListener {
        private float downX;
        private boolean dragging;

        @SuppressLint("ClickableViewAccessibility") // Taps fall through to performClick().
        @Override
        public boolean onTouch(View view, MotionEvent event) {
            if (cardLeaving) {
                return true;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    dragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - downX;
                    if (!dragging && Math.abs(dx) > view.getWidth() * 0.04f) {
                        dragging = true;
                        view.getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    if (dragging) {
                        view.setTranslationX(dx);
                        view.setRotation(MAX_ROTATION * dx / Math.max(1, view.getWidth()));
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!dragging) {
                        view.performClick();
                        return true;
                    }
                    float moved = view.getTranslationX();
                    if (Math.abs(moved) > view.getWidth() * SWIPE_THRESHOLD) {
                        flingCard(moved > 0);
                    } else {
                        springBack(view);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    springBack(view);
                    return true;
                default:
                    return false;
            }
        }

        private void springBack(View view) {
            view.animate().translationX(0f).rotation(0f).setDuration(160L).start();
        }
    }

    // ---- Matches ----

    private void setUpMatches() {
        PosterAdapter posters = new PosterAdapter(DefaultPosterLookup.get(), this, true);
        RecyclerView list = findViewById(R.id.party_matches);
        list.setLayoutManager(new GridLayoutManager(this,
                getResources().getInteger(R.integer.poster_grid_columns)));
        list.addItemDecoration(new GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.screen_margin),
                getResources().getDimensionPixelSize(R.dimen.browse_grid_gap)));
        list.setAdapter(posters);
        TextView empty = findViewById(R.id.party_matches_empty);
        viewModel.getMatches().observe(this, matches -> {
            posters.submit(matches);
            tabs.setSecondText(getString(R.string.party_tab_matches, matches.size()));
            empty.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
            empty.setText(viewModel.isRoundDone() ? R.string.party_no_matches_done
                    : R.string.party_no_matches);
        });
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
