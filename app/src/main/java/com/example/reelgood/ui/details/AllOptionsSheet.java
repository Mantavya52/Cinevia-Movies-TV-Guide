package com.example.reelgood.ui.details;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.reelgood.R;
import com.example.reelgood.data.model.MediaDetails;
import com.example.reelgood.data.model.WatchOption;
import com.example.reelgood.ui.common.ServiceApps;
import com.example.reelgood.ui.common.ServiceBadges;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/** "All Options to Play": every service the title is on, with how (subscription, free...). */
public class AllOptionsSheet extends BottomSheetDialogFragment {

    static final String TAG = "all_options";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_all_options, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.sheet_close).setOnClickListener(v -> dismiss());

        DetailsViewModel viewModel = new ViewModelProvider(requireActivity())
                .get(DetailsViewModel.class);
        DetailsViewModel.State state = viewModel.getState().getValue();
        MediaDetails details = state != null ? state.details : null;
        if (details == null) {
            dismiss();
            return;
        }
        LinearLayout rows = view.findViewById(R.id.sheet_rows);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int index = 0;
        for (WatchOption option : details.watchOptions) {
            View row = inflater.inflate(R.layout.item_sheet_option, rows, false);
            ServiceBadges.apply(row.findViewById(R.id.option_logo), option.service,
                    R.drawable.bg_logo_badge);
            ((TextView) row.findViewById(R.id.option_name)).setText(option.service.getName());
            ((TextView) row.findViewById(R.id.option_offer)).setText(option.getLabelRes());
            row.setOnClickListener(v -> {
                ServiceApps.play(requireContext(), option.service, details.watchLink);
                dismiss();
            });
            // Rows go above the JustWatch credit, which is the last child.
            rows.addView(row, index++);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        View sheet = dialog == null ? null
                : dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (sheet != null) {
            // The layout draws its own light, rounded panel.
            sheet.setBackgroundColor(Color.TRANSPARENT);
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }
}
