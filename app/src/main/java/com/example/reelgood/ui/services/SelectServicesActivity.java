package com.example.reelgood.ui.services;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.repository.SelectionRepository;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.ServiceApps;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.common.ViewAnimations;
import com.example.reelgood.ui.main.MainActivity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Onboarding step 3: choose the services you have. "Done" slides up once at least one is picked;
 * it saves the picks, marks onboarding done and opens home. The close button returns to the
 * country screen. Opened from Settings or Discover (edit mode) it starts with the saved picks,
 * and "Done" saves and goes back.
 */
public class SelectServicesActivity extends BaseActivity implements ServicesAdapter.Listener {

    private static final String EXTRA_EDIT = "edit";

    private SelectServicesViewModel viewModel;
    private ServicesAdapter adapter;
    private View doneButton;
    private boolean edit;

    /** Services picker opened from Settings / Discover to change the saved picks. */
    @NonNull
    public static Intent editIntent(@NonNull Context context) {
        return new Intent(context, SelectServicesActivity.class).putExtra(EXTRA_EDIT, true);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_services);
        applySystemBarPadding(findViewById(R.id.services_root));
        edit = getIntent().getBooleanExtra(EXTRA_EDIT, false);

        new ToolbarController(findViewById(R.id.toolbar))
                .setTitle(R.string.select_services_title)
                .setNavigation(edit ? R.drawable.ic_back : R.drawable.ic_close,
                        edit ? R.string.action_back : R.string.action_close, v -> finish());

        viewModel = new ViewModelProvider(this).get(SelectServicesViewModel.class);
        if (edit) {
            viewModel.preselect(SelectionRepository.getInstance().getServiceIds());
        }
        doneButton = findViewById(R.id.services_done);
        doneButton.setOnClickListener(v -> save());

        setUpList();
        viewModel.getSelectedIds().observe(this, this::render);
    }

    private void setUpList() {
        RecyclerView list = findViewById(R.id.services_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ServicesAdapter(viewModel.getItems(), this);
        list.setAdapter(adapter);
    }

    @Override
    public void onServiceClick(@NonNull StreamingService service) {
        viewModel.toggle(service);
    }

    @Override
    public void onAddAll(@NonNull List<StreamingService> services) {
        viewModel.addAll(services);
    }

    @Override
    public void onAddInstalled() {
        List<StreamingService> installed = ServiceApps.installed(this, viewModel.getServices());
        viewModel.addAll(installed);
        Toast.makeText(this, installed.isEmpty() ? R.string.select_services_none_installed
                : R.string.select_services_installed_added, Toast.LENGTH_SHORT).show();
    }

    private void render(@NonNull Set<String> selectedIds) {
        adapter.setSelectedIds(selectedIds);
        if (selectedIds.isEmpty()) {
            ViewAnimations.slideDownOut(doneButton);
        } else {
            ViewAnimations.slideUpIn(doneButton);
        }
    }

    /** Saves the picks; during onboarding also finishes it and opens the home screen. */
    private void save() {
        Set<String> ids = viewModel.getSelectedIds().getValue();
        SelectionRepository.getInstance().setServiceIds(ids != null ? ids : new HashSet<>());
        if (edit) {
            finish();
            return;
        }
        UserPreferences.getInstance().setOnboarded(true);
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
