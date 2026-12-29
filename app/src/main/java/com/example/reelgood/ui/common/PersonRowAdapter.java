package com.example.reelgood.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;
import com.example.reelgood.data.model.CreditPerson;
import com.example.reelgood.data.remote.TmdbImages;

/** Person rows ({@code item_person_row}): Cast & Crew search results. */
public class PersonRowAdapter extends ListAdapter<CreditPerson, PersonRowAdapter.PersonRowHolder> {

    private static final DiffUtil.ItemCallback<CreditPerson> DIFF =
            new DiffUtil.ItemCallback<CreditPerson>() {
                @Override
                public boolean areItemsTheSame(@NonNull CreditPerson a, @NonNull CreditPerson b) {
                    return a.personId == b.personId;
                }

                @Override
                public boolean areContentsTheSame(@NonNull CreditPerson a,
                                                  @NonNull CreditPerson b) {
                    return a.name.equals(b.name)
                            && android.text.TextUtils.equals(a.subtitle, b.subtitle)
                            && android.text.TextUtils.equals(a.profilePath, b.profilePath);
                }
            };

    private final Consumer<CreditPerson> onClick;

    public PersonRowAdapter(@NonNull Consumer<CreditPerson> onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public PersonRowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_person_row, parent, false);
        return new PersonRowHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonRowHolder holder, int position) {
        CreditPerson person = getItem(position);
        holder.bind(person);
        holder.itemView.setOnClickListener(v -> onClick.accept(person));
    }

    @Override
    public void onViewRecycled(@NonNull PersonRowHolder holder) {
        Images.clear(holder.photo);
    }

    /** Binds one row; also used for rows added straight into a layout (details screen). */
    public static final class PersonRowHolder extends RecyclerView.ViewHolder {
        final ImageView photo;
        private final TextView initials;
        private final TextView name;
        private final TextView subtitle;
        private final int photoSizePx;

        public PersonRowHolder(@NonNull View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.person_row_photo);
            initials = itemView.findViewById(R.id.person_row_initials);
            name = itemView.findViewById(R.id.person_row_name);
            subtitle = itemView.findViewById(R.id.person_row_subtitle);
            photoSizePx = itemView.getResources().getDimensionPixelSize(R.dimen.person_row_photo);
        }

        public void bind(@NonNull CreditPerson person) {
            name.setText(person.name);
            String line = Labels.ofPerson(itemView.getContext(), person.subtitle);
            subtitle.setText(line);
            subtitle.setVisibility(line == null ? View.GONE : View.VISIBLE);
            initials.setText(Initials.of(person.name));
            Images.loadCircle(photo, TmdbImages.profile(person.profilePath, photoSizePx));
            itemView.setContentDescription(line == null ? person.name
                    : person.name + ", " + line);
        }
    }
}
