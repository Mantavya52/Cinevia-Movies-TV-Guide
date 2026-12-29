package com.example.reelgood.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.model.EpisodeInfo;
import com.example.reelgood.ui.language.AppLanguage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/** "Aired Dec 2, 2013" / "Airs today" / "Airs Jan 5, 2027" for an episode. */
public final class EpisodeDates {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM);

    private EpisodeDates() {
    }

    @Nullable
    public static String describe(@NonNull Context context, @NonNull EpisodeInfo episode) {
        LocalDate date = episode.getAirLocalDate();
        if (date == null) {
            return null;
        }
        LocalDate today = LocalDate.now();
        if (date.isEqual(today)) {
            return context.getString(R.string.episode_airs_today);
        }
        return context.getString(date.isBefore(today) ? R.string.episode_aired
                : R.string.episode_airs, FORMAT.withLocale(AppLanguage.locale(context)).format(date));
    }
}
