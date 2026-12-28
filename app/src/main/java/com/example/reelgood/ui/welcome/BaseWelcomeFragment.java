package com.example.reelgood.ui.welcome;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.reelgood.R;

/** Fills in the title and text every welcome screen has, and gives access to the answers. */
public abstract class BaseWelcomeFragment extends Fragment {

    protected WelcomeViewModel viewModel;

    protected BaseWelcomeFragment(@LayoutRes int layout) {
        super(layout);
    }

    @NonNull
    protected abstract WelcomeStep getStep();

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(WelcomeViewModel.class);
        ((TextView) view.findViewById(R.id.welcome_title)).setText(getStep().title);
        ((TextView) view.findViewById(R.id.welcome_body)).setText(getStep().body);
    }
}
