package com.example.reelgood.ui.country;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.common.ViewAnimations;
import com.example.reelgood.ui.services.SelectServicesActivity;

/**
 * Onboarding step 2: pick a country. The green "Done" button slides up after a pick
 * and opens the services picker.
 */
public class SelectCountryActivity extends BaseActivity {

    private SelectCountryViewModel viewModel;
    private CountryAdapter adapter;
    private View doneButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_country);
        applySystemBarPadding(findViewById(R.id.country_root));

        new ToolbarController(findViewById(R.id.toolbar)).setTitle(R.string.select_country_title);

        viewModel = new ViewModelProvider(this).get(SelectCountryViewModel.class);
        doneButton = findViewById(R.id.country_done);
        doneButton.setOnClickListener(v -> startActivity(new Intent(this, SelectServicesActivity.class)));

        setUpList();
        viewModel.getSelectedCode().observe(this, this::render);
    }

    private void setUpList() {
        RecyclerView list = findViewById(R.id.country_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CountryAdapter(viewModel.getCountries(), viewModel::select);
        list.setAdapter(adapter);
    }

    private void render(@Nullable String selectedCode) {
        adapter.setSelectedCode(selectedCode);
        if (selectedCode != null) {
            ViewAnimations.slideUpIn(doneButton);
        }
    }
}
