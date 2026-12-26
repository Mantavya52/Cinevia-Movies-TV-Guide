package com.example.reelgood.ui.services;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.MainActivity;
import com.example.reelgood.R;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.common.ViewAnimations;

import java.util.Set;

/**
 * Onboarding step 3: choose the services you have. "Done" slides up once at least one is picked.
 * The close button returns to the country screen.
 */
public class SelectServicesActivity extends BaseActivity {

    private SelectServicesViewModel viewModel;
    private ServicesAdapter adapter;
    private View doneButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_services);
        applySystemBarPadding(findViewById(R.id.services_root));

        new ToolbarController(findViewById(R.id.toolbar))
                .setTitle(R.string.select_services_title)
                .setNavigation(R.drawable.ic_close, R.string.action_close, v -> finish());

        viewModel = new ViewModelProvider(this).get(SelectServicesViewModel.class);
        doneButton = findViewById(R.id.services_done);
        doneButton.setOnClickListener(v -> openHome());

        setUpList();
        viewModel.getSelectedIds().observe(this, this::render);
    }

    private void setUpList() {
        RecyclerView list = findViewById(R.id.services_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ServicesAdapter(viewModel.getItems(), viewModel::toggle);
        list.setAdapter(adapter);
    }

    private void render(@NonNull Set<String> selectedIds) {
        adapter.setSelectedIds(selectedIds);
        if (selectedIds.isEmpty()) {
            ViewAnimations.slideDownOut(doneButton);
        } else {
            ViewAnimations.slideUpIn(doneButton);
        }
    }

    /** Finishes onboarding. MainActivity is a stand-in until the Discover screen is built. */
    private void openHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
