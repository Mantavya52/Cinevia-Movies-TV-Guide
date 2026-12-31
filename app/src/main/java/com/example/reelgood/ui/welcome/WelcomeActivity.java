package com.example.reelgood.ui.welcome;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.reelgood.R;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.country.SelectCountryActivity;
import com.example.reelgood.ui.language.AppLanguage;

/**
 * The 12 welcome screens shown to new users, followed by Select Country. Pages move only with the
 * button and the phone's back, because some need an answer first. Only the
 * language changes the app; the other answers do nothing.
 */
public class WelcomeActivity extends BaseActivity {

    private WelcomeViewModel viewModel;
    private ViewPager2 pager;
    private TextView button;
    private OnBackPressedCallback previousPage;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);
        applySystemBarPadding(findViewById(R.id.welcome_root));

        viewModel = new ViewModelProvider(this).get(WelcomeViewModel.class);
        viewModel.startWith(WelcomeStep.LANGUAGE, AppLanguage.currentIndex(this));
        pager = findViewById(R.id.welcome_pager);
        button = findViewById(R.id.welcome_button);

        previousPage = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                pager.setCurrentItem(pager.getCurrentItem() - 1);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, previousPage);
        button.setOnClickListener(v -> goNext());

        pager.setUserInputEnabled(false);
        pager.setAdapter(new WelcomePagerAdapter(this, WelcomeStep.WELCOME));
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                render();
            }
        });
        viewModel.getChanges().observe(this, version -> render());
    }

    /** The pager has its restored page by now (after rotation). */
    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void goNext() {
        WelcomeStep step = currentStep();
        if (!viewModel.isComplete(step)) {
            return;
        }
        if (step == WelcomeStep.LANGUAGE
                && viewModel.firstPick(step) != AppLanguage.currentIndex(this)) {
            // The screen restarts in the new language, already on the next page.
            pager.setCurrentItem(pager.getCurrentItem() + 1, false);
            AppLanguage.apply(this, viewModel.firstPick(step));
            return;
        }
        if (pager.getCurrentItem() < WelcomeStep.WELCOME.size() - 1) {
            pager.setCurrentItem(pager.getCurrentItem() + 1);
            return;
        }
        startActivity(new Intent(this, SelectCountryActivity.class),
                ActivityOptions.makeCustomAnimation(this,
                        android.R.anim.fade_in, android.R.anim.fade_out).toBundle());
    }

    private WelcomeStep currentStep() {
        return WelcomeStep.WELCOME.get(pager.getCurrentItem());
    }

    /** Button and back handling for the current page and its answers. */
    private void render() {
        WelcomeStep step = currentStep();
        previousPage.setEnabled(step.ordinal() > 0);
        button.setEnabled(viewModel.isComplete(step));
        int missing = step.minPicks - viewModel.countPicks(step);
        if (missing > 0) {
            button.setText(getResources().getQuantityString(
                    R.plurals.welcome_pick_more, missing, missing));
        } else {
            button.setText(R.string.welcome_continue);
        }
    }
}
