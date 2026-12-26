package com.example.reelgood.ui.common;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelgood.R;

/**
 * ViewHolder for {@code item_selectable_row}, shared by the country and service lists.
 * Adapters fill the logo slot with either a flag or a text badge, then set the selection.
 */
public class SelectableRowViewHolder extends RecyclerView.ViewHolder {

    private final ImageView flag;
    private final TextView badge;
    private final TextView title;
    private final TextView subtitle;

    public SelectableRowViewHolder(@NonNull View itemView) {
        super(itemView);
        flag = itemView.findViewById(R.id.row_flag);
        badge = itemView.findViewById(R.id.row_badge);
        title = itemView.findViewById(R.id.row_title);
        subtitle = itemView.findViewById(R.id.row_subtitle);

        // Round the flag corners using the badge shape as outline.
        flag.setBackgroundResource(R.drawable.bg_logo_badge);
        flag.setClipToOutline(true);
    }

    @NonNull
    public static SelectableRowViewHolder create(@NonNull ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_selectable_row, parent, false);
        return new SelectableRowViewHolder(view);
    }

    public void bindText(@NonNull String titleText, @Nullable String subtitleText,
                         @StyleRes int titleAppearance) {
        title.setText(titleText);
        title.setTextAppearance(titleAppearance);
        subtitle.setText(subtitleText);
        subtitle.setVisibility(subtitleText == null ? View.GONE : View.VISIBLE);
    }

    public void showFlag(@DrawableRes int flagRes) {
        badge.setVisibility(View.GONE);
        flag.setVisibility(View.VISIBLE);
        flag.setImageResource(flagRes);
    }

    /** Placeholder logo: rounded box tinted with the brand colour, or the gradient "FREE" box. */
    public void showBadge(@NonNull String label, @ColorInt int background, @ColorInt int textColor,
                          boolean gradient) {
        flag.setVisibility(View.GONE);
        badge.setVisibility(View.VISIBLE);
        badge.setText(label);
        badge.setTextColor(textColor);
        if (gradient) {
            badge.setBackgroundResource(R.drawable.bg_free_badge);
            ViewCompat.setBackgroundTintList(badge, null);
        } else {
            badge.setBackgroundResource(R.drawable.bg_logo_badge);
            ViewCompat.setBackgroundTintList(badge, ColorStateList.valueOf(background));
        }
    }

    /** Selected state drives the purple card + check mark via drawable selectors. */
    public void setChecked(boolean checked) {
        itemView.setSelected(checked);
        itemView.setContentDescription(title.getText() + ", " + itemView.getContext().getString(
                checked ? R.string.cd_selected : R.string.cd_not_selected));
    }
}
