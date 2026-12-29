package com.example.reelgood.ui.country;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.Country;
import com.example.reelgood.ui.common.Labels;
import com.example.reelgood.ui.common.SelectableRowViewHolder;

import java.util.List;

/** Country cards: flag, name and a single-choice radio. */
public class CountryAdapter extends RecyclerView.Adapter<SelectableRowViewHolder> {

    public interface OnCountryClickListener {
        void onCountryClick(@NonNull Country country);
    }

    private static final Object PAYLOAD_SELECTION = new Object();

    private final List<Country> countries;
    private final OnCountryClickListener listener;
    @Nullable
    private String selectedCode;

    public CountryAdapter(@NonNull List<Country> countries, @NonNull OnCountryClickListener listener) {
        this.countries = countries;
        this.listener = listener;
    }

    /** Updates only the rows whose state changed, so the selection cross-fade can play. */
    public void setSelectedCode(@Nullable String code) {
        String previous = selectedCode;
        selectedCode = code;
        for (int i = 0; i < countries.size(); i++) {
            String itemCode = countries.get(i).getCode();
            if (itemCode.equals(previous) || itemCode.equals(code)) {
                notifyItemChanged(i, PAYLOAD_SELECTION);
            }
        }
    }

    @NonNull
    @Override
    public SelectableRowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return SelectableRowViewHolder.create(parent);
    }

    @Override
    public void onBindViewHolder(@NonNull SelectableRowViewHolder holder, int position) {
        Country country = countries.get(position);
        holder.bindText(Labels.of(holder.itemView.getContext(), country.getName()), null,
                R.style.TextAppearance_ReelGood_RowTitle);
        holder.showFlag(country.getFlagRes());
        holder.setChecked(country.getCode().equals(selectedCode));
        holder.itemView.setOnClickListener(v -> listener.onCountryClick(country));
    }

    @Override
    public void onBindViewHolder(@NonNull SelectableRowViewHolder holder, int position,
                                 @NonNull List<Object> payloads) {
        if (payloads.contains(PAYLOAD_SELECTION)) {
            holder.setChecked(countries.get(position).getCode().equals(selectedCode));
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    @Override
    public int getItemCount() {
        return countries.size();
    }
}
