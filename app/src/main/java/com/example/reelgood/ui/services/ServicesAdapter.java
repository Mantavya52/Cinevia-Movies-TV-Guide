package com.example.reelgood.ui.services;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.ui.common.SelectableRowViewHolder;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Multi-type adapter: intro block, section headers and selectable service cards. */
public class ServicesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /** Taps on the list; handled by SelectServicesActivity. */
    public interface Listener {
        void onServiceClick(@NonNull StreamingService service);

        /** A section's "+ Add All". */
        void onAddAll(@NonNull List<StreamingService> services);

        /** "+ Add All Your Installed Services". */
        void onAddInstalled();
    }

    private static final Object PAYLOAD_SELECTION = new Object();

    private final List<ServiceListItem> items;
    private final Listener listener;
    private Set<String> selectedIds = Collections.emptySet();

    public ServicesAdapter(@NonNull List<ServiceListItem> items, @NonNull Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    /** Refreshes only rows whose checked state changed. */
    public void setSelectedIds(@NonNull Set<String> ids) {
        Set<String> previous = selectedIds;
        selectedIds = ids;
        for (int i = 0; i < items.size(); i++) {
            StreamingService service = items.get(i).getService();
            if (service != null
                    && previous.contains(service.getId()) != ids.contains(service.getId())) {
                notifyItemChanged(i, PAYLOAD_SELECTION);
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case ServiceListItem.TYPE_INTRO:
                return new IntroHolder(
                        inflater.inflate(R.layout.item_services_intro, parent, false), listener);
            case ServiceListItem.TYPE_HEADER:
                return new HeaderHolder(inflater.inflate(R.layout.item_section_header, parent, false));
            case ServiceListItem.TYPE_SERVICE:
            default:
                return SelectableRowViewHolder.create(parent);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ServiceListItem item = items.get(position);
        if (holder instanceof HeaderHolder) {
            HeaderHolder header = (HeaderHolder) holder;
            header.title.setText(item.getHeaderTitleRes());
            header.addAll.setOnClickListener(v -> listener.onAddAll(item.getSectionServices()));
        } else if (holder instanceof SelectableRowViewHolder) {
            bindService((SelectableRowViewHolder) holder, item.getService());
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position,
                                 @NonNull List<Object> payloads) {
        StreamingService service = items.get(position).getService();
        if (payloads.contains(PAYLOAD_SELECTION) && service != null
                && holder instanceof SelectableRowViewHolder) {
            ((SelectableRowViewHolder) holder).setChecked(selectedIds.contains(service.getId()));
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    private void bindService(SelectableRowViewHolder holder, StreamingService service) {
        Context context = holder.itemView.getContext();
        boolean bundle = service.isFreeBundle();
        holder.bindText(bundle ? context.getString(R.string.free_bundle_name) : service.getName(),
                bundle ? context.getString(R.string.free_bundle_about) : service.getDescription(),
                R.style.TextAppearance_ReelGood_RowTitle_Bold);
        holder.showBadge(service.getBadgeLabel(), service.getBadgeColor(),
                service.getBadgeTextColor(), service.isFreeBundle());
        holder.setChecked(selectedIds.contains(service.getId()));
        holder.itemView.setOnClickListener(v -> listener.onServiceClick(service));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Static text; only the "installed services" link is tappable. */
    static class IntroHolder extends RecyclerView.ViewHolder {
        IntroHolder(@NonNull View itemView, @NonNull Listener listener) {
            super(itemView);
            itemView.findViewById(R.id.services_add_installed)
                    .setOnClickListener(v -> listener.onAddInstalled());
        }
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final View addAll;

        HeaderHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.section_title);
            addAll = itemView.findViewById(R.id.section_add_all);
        }
    }
}
