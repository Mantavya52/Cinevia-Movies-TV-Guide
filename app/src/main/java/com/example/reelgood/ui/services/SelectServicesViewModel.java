package com.example.reelgood.ui.services;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.reelgood.data.model.ServiceSection;
import com.example.reelgood.data.model.StreamingService;
import com.example.reelgood.data.repository.ServiceRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Builds the flat list shown on the services screen and keeps track of picked service ids.
 * A service listed in several sections (e.g. Netflix) shares one id, so it toggles everywhere.
 */
public class SelectServicesViewModel extends ViewModel {

    private final List<ServiceListItem> items;
    private final MutableLiveData<Set<String>> selectedIds =
            new MutableLiveData<>(Collections.emptySet());
    private boolean preselected;

    public SelectServicesViewModel() {
        items = buildItems(ServiceRepository.getInstance().getSections());
    }

    @NonNull
    public List<ServiceListItem> getItems() {
        return items;
    }

    /** Every listed service in list order; one in several sections appears several times. */
    @NonNull
    public List<StreamingService> getServices() {
        List<StreamingService> services = new ArrayList<>();
        for (ServiceListItem item : items) {
            if (item.getService() != null) {
                services.add(item.getService());
            }
        }
        return services;
    }

    @NonNull
    public LiveData<Set<String>> getSelectedIds() {
        return selectedIds;
    }

    /** Starts with the saved services (edit mode); only the first call counts. */
    public void preselect(@NonNull Set<String> ids) {
        if (!preselected) {
            preselected = true;
            selectedIds.setValue(Collections.unmodifiableSet(new HashSet<>(ids)));
        }
    }

    public void toggle(@NonNull StreamingService service) {
        Set<String> current = selectedIds.getValue();
        Set<String> updated = current == null ? new HashSet<>() : new HashSet<>(current);
        if (!updated.remove(service.getId())) {
            updated.add(service.getId());
        }
        selectedIds.setValue(Collections.unmodifiableSet(updated));
    }

    /** Picks all of {@code services}, keeping what is already picked. */
    public void addAll(@NonNull List<StreamingService> services) {
        Set<String> current = selectedIds.getValue();
        Set<String> updated = current == null ? new HashSet<>() : new HashSet<>(current);
        for (StreamingService service : services) {
            updated.add(service.getId());
        }
        if (!updated.equals(current)) {
            selectedIds.setValue(Collections.unmodifiableSet(updated));
        }
    }

    private static List<ServiceListItem> buildItems(List<ServiceSection> sections) {
        List<ServiceListItem> list = new ArrayList<>();
        list.add(ServiceListItem.intro());
        for (ServiceSection section : sections) {
            list.add(ServiceListItem.header(section.getTitleRes(), section.getServices()));
            for (StreamingService service : section.getServices()) {
                list.add(ServiceListItem.service(service));
            }
        }
        return Collections.unmodifiableList(list);
    }
}
