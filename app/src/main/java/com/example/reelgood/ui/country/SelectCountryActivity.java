package com.example.reelgood.ui.country;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.services.SelectServicesActivity;

/**
 * Onboarding, after the welcome screens: pick a country (the USA is picked at first). The button saves it
 * and opens the services picker. Opened from Settings or Discover (edit mode) it starts on the
 * saved country, and "Done" saves and goes back.
 */
public class SelectCountryActivity extends BaseActivity {

    private static final String EXTRA_EDIT = "edit";

    private SelectCountryViewModel viewModel;
    private CountryAdapter adapter;

    /** Country picker opened from Settings / Discover to change the saved country. */
    @NonNull
    public static Intent editIntent(@NonNull Context context) {
        return new Intent(context, SelectCountryActivity.class).putExtra(EXTRA_EDIT, true);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_country);
        applySystemBarPadding(findViewById(R.id.country_root));

        boolean edit = getIntent().getBooleanExtra(EXTRA_EDIT, false);
        ToolbarController toolbar = new ToolbarController(findViewById(R.id.toolbar))
                .setTitle(R.string.select_country_title);
        if (edit) {
            toolbar.setNavigation(R.drawable.ic_back, R.string.action_back, v -> finish());
        }

        viewModel = new ViewModelProvider(this).get(SelectCountryViewModel.class);
        // The saved country; the USA for new users.
        viewModel.preselect(SelectionRepository.getInstance().getCountry().getCode());
        TextView doneButton = findViewById(R.id.country_done);
        doneButton.setText(edit ? R.string.action_done : R.string.welcome_continue);
        doneButton.setOnClickListener(v -> {
            String code = viewModel.getSelectedCode().getValue();
            if (code != null) {
                SelectionRepository.getInstance().setCountry(code);
            }
            if (edit) {
                finish();
            } else {
                startActivity(new Intent(this, SelectServicesActivity.class));
            }
        });

        setUpList();
        viewModel.getSelectedCode().observe(this, adapter::setSelectedCode);
    }

    private void setUpList() {
        RecyclerView list = findViewById(R.id.country_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CountryAdapter(viewModel.getCountries(), viewModel::select);
        list.setAdapter(adapter);
    }
}
