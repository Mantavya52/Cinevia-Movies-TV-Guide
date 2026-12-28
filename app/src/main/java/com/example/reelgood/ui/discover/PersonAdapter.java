package com.example.reelgood.ui.discover;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.Person;
import com.example.reelgood.data.remote.TmdbImages;
import com.example.reelgood.ui.common.Images;
import com.example.reelgood.ui.common.Initials;

import java.util.ArrayList;
import java.util.List;

/**
 * "Popular Actors & Directors" cards. The initials show until the profile photo loads,
 * or stay when there is no photo. Empty cards stand in while the row loads.
 */
class PersonAdapter extends RecyclerView.Adapter<PersonAdapter.PersonViewHolder> {

    private final Consumer<Person> onClick;
    private final List<Person> people = new ArrayList<>();
    private int placeholderCount;

    PersonAdapter(@NonNull Consumer<Person> onClick) {
        this.onClick = onClick;
    }

    @SuppressLint("NotifyDataSetChanged") // Whole list is swapped when the row is re-bound.
    void submit(@NonNull List<Person> newPeople) {
        people.clear();
        people.addAll(newPeople);
        placeholderCount = 0;
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    void showPlaceholders(int count) {
        people.clear();
        placeholderCount = count;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PersonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_person_card, parent, false);
        return new PersonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonViewHolder holder, int position) {
        if (people.isEmpty()) {
            holder.bindPlaceholder();
            holder.itemView.setOnClickListener(null);
        } else {
            Person person = people.get(position);
            holder.bind(person);
            holder.itemView.setOnClickListener(v -> onClick.accept(person));
        }
    }

    @Override
    public void onViewRecycled(@NonNull PersonViewHolder holder) {
        Images.clear(holder.photo);
    }

    @Override
    public int getItemCount() {
        return people.isEmpty() ? placeholderCount : people.size();
    }

    static final class PersonViewHolder extends RecyclerView.ViewHolder {
        final TextView avatar;
        final ImageView photo;
        final TextView name;
        private final int photoSizePx;

        PersonViewHolder(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.person_avatar);
            photo = itemView.findViewById(R.id.person_photo);
            name = itemView.findViewById(R.id.person_name);
            photoSizePx = itemView.getResources().getDimensionPixelSize(R.dimen.person_avatar_size);
        }

        void bind(@NonNull Person person) {
            name.setText(person.getName());
            avatar.setText(Initials.of(person.getName()));
            Images.loadCircle(photo, TmdbImages.profile(person.getProfilePath(), photoSizePx));
        }

        void bindPlaceholder() {
            name.setText(null);
            avatar.setText(null);
            Images.clear(photo);
        }
    }
}
