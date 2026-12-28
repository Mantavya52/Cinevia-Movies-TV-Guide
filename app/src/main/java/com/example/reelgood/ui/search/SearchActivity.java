package com.example.reelgood.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.MediaItem;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.DefaultPosterLookup;
import com.example.reelgood.ui.common.EndlessScrollListener;
import com.example.reelgood.ui.common.GridSpacingDecoration;
import com.example.reelgood.ui.common.Navigator;
import com.example.reelgood.ui.common.PersonRowAdapter;
import com.example.reelgood.ui.common.PosterAdapter;
import com.example.reelgood.ui.common.PosterMenu;
import com.example.reelgood.ui.common.StatusAdapter;
import com.example.reelgood.ui.common.TabBarController;

/**
 * Search screen: titles in a poster grid, people in rows. The keyboard opens right away;
 * results follow the text after a short pause.
 */
public class SearchActivity extends BaseActivity implements PosterAdapter.Listener {

    private SearchViewModel viewModel;
    private RecyclerView titleList;
    private RecyclerView peopleList;
    private View intro;
    private TextView introText;
    private EditText field;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        applySystemBarPadding(findViewById(R.id.search_root));
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        titleList = findViewById(R.id.search_titles);
        peopleList = findViewById(R.id.search_people);
        intro = findViewById(R.id.search_intro);
        introText = findViewById(R.id.search_intro_text);
        field = findViewById(R.id.search_field);

        findViewById(R.id.search_close).setOnClickListener(v -> finish());
        setUpPromo(findViewById(R.id.search_promo_party), R.drawable.ic_promo_group,
                R.string.promo_group_title, R.string.promo_group_body,
                R.string.promo_group_button, v -> Navigator.searchParty(this));
        setUpPromo(findViewById(R.id.search_promo_roulette), R.drawable.ic_promo_roulette,
                R.string.promo_roulette_title, R.string.promo_roulette_body,
                R.string.promo_roulette_button, v -> Navigator.roulette(this));

        TabBarController tabs = new TabBarController(findViewById(R.id.search_tabs),
                R.string.search_tab_titles, R.string.search_tab_people, index -> {
                    viewModel.setTab(index);
                    render();
                });
        tabs.select(viewModel.getTab(), false);

        setUpTitles();
        setUpPeople();

        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setQuery(s.toString());
                render();
            }
        });
        field.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                return true;
            }
            return false;
        });
        if (savedInstanceState == null) {
            field.requestFocus();
        }
        render();
    }

    private void setUpPromo(View card, @DrawableRes int icon, @StringRes int title,
                            @StringRes int body, @StringRes int button,
                            View.OnClickListener onClick) {
        ((ImageView) card.findViewById(R.id.promo_icon)).setImageResource(icon);
        ((TextView) card.findViewById(R.id.promo_title)).setText(title);
        ((TextView) card.findViewById(R.id.promo_body)).setText(body);
        TextView action = card.findViewById(R.id.promo_button);
        action.setText(button);
        action.setOnClickListener(onClick);
    }

    private void setUpTitles() {
        PosterAdapter posters = new PosterAdapter(DefaultPosterLookup.get(), this, true);
        StatusAdapter status = new StatusAdapter(viewModel::retry);
        int columns = getResources().getInteger(R.integer.poster_grid_columns);
        GridLayoutManager layoutManager = new GridLayoutManager(this, columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return position < posters.getItemCount() ? 1 : columns;
            }
        });
        titleList.setLayoutManager(layoutManager);
        titleList.addItemDecoration(new GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.screen_margin),
                getResources().getDimensionPixelSize(R.dimen.browse_grid_gap)));
        titleList.setAdapter(new ConcatAdapter(posters, status));
        titleList.addOnScrollListener(new EndlessScrollListener(viewModel::loadMoreTitles));
        titleList.addOnScrollListener(hideKeyboardOnDrag());

        viewModel.getTitles().observe(this, results -> {
            posters.submit(results.items);
            showStatus(status, results.loading, results.failed,
                    results.items.isEmpty() && !results.query.isEmpty(), results.query);
        });
    }

    private void setUpPeople() {
        PersonRowAdapter rows = new PersonRowAdapter(
                person -> Navigator.person(this, person.personId, person.name));
        StatusAdapter status = new StatusAdapter(viewModel::retry);
        peopleList.setLayoutManager(new LinearLayoutManager(this));
        peopleList.setAdapter(new ConcatAdapter(rows, status));
        peopleList.addOnScrollListener(new EndlessScrollListener(viewModel::loadMorePeople));
        peopleList.addOnScrollListener(hideKeyboardOnDrag());

        viewModel.getPeople().observe(this, results -> {
            rows.submitList(results.items);
            showStatus(status, results.loading, results.failed,
                    results.items.isEmpty() && !results.query.isEmpty(), results.query);
        });
    }

    private void showStatus(StatusAdapter status, boolean loading, boolean failed,
                            boolean empty, String query) {
        if (loading) {
            status.show(StatusAdapter.State.LOADING, null);
        } else if (failed) {
            status.show(StatusAdapter.State.ERROR, getString(R.string.error_load));
        } else if (empty) {
            status.show(StatusAdapter.State.MESSAGE, getString(R.string.search_no_results, query));
        } else {
            status.show(StatusAdapter.State.HIDDEN, null);
        }
    }

    /** Hint and cards with nothing typed; otherwise the open tab's results. */
    private void render() {
        boolean empty = viewModel.getQuery().isEmpty();
        boolean titles = viewModel.getTab() == SearchViewModel.TAB_TITLES;
        intro.setVisibility(empty ? View.VISIBLE : View.GONE);
        introText.setText(titles ? R.string.search_intro_titles : R.string.search_intro_people);
        titleList.setVisibility(!empty && titles ? View.VISIBLE : View.GONE);
        peopleList.setVisibility(!empty && !titles ? View.VISIBLE : View.GONE);
    }

    private RecyclerView.OnScrollListener hideKeyboardOnDrag() {
        return new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    hideKeyboard();
                }
            }
        };
    }

    private void hideKeyboard() {
        InputMethodManager keyboard = getSystemService(InputMethodManager.class);
        if (keyboard != null) {
            keyboard.hideSoftInputFromWindow(field.getWindowToken(), 0);
        }
        field.clearFocus();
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
