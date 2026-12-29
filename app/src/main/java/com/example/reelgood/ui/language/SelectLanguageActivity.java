package com.example.reelgood.ui.language;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.reelgood.R;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.ToolbarController;
import com.example.reelgood.ui.welcome.WelcomeStep;
import com.example.reelgood.ui.welcome.WelcomeViewModel;

/** Opened from Settings: the onboarding language page with a back button and "Done". */
public class SelectLanguageActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // The page inside reads its picked answer from this view model.
        WelcomeViewModel viewModel = new ViewModelProvider(this).get(WelcomeViewModel.class);
        viewModel.startWith(WelcomeStep.LANGUAGE, AppLanguage.currentIndex(this));
        setContentView(R.layout.activity_select_language);
        applySystemBarPadding(findViewById(R.id.language_root));

        new ToolbarController(findViewById(R.id.toolbar))
                .setTitle(R.string.settings_language)
                .setNavigation(R.drawable.ic_back, R.string.action_back, v -> finish());
        findViewById(R.id.language_done).setOnClickListener(v -> {
            AppLanguage.apply(this, viewModel.firstPick(WelcomeStep.LANGUAGE));
            finish();
        });
    }
}
