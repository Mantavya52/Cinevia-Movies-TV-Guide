package com.example.reelgood.ui.language;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.reelgood.R;

import java.util.Arrays;
import java.util.Locale;

/**
 * The language of the app's own texts. The choice is stored by Android (13+) or AppCompat;
 * until one is made, the app follows the phone and falls back to English.
 */
public final class AppLanguage {

    private AppLanguage() {
    }

    /** Position in the language lists (R.array.language_*) of the language on screen now. */
    public static int currentIndex(@NonNull Context context) {
        String[] codes = context.getResources().getStringArray(R.array.language_codes);
        int index = Arrays.asList(codes).indexOf(context.getString(R.string.language_code));
        return Math.max(index, 0);
    }

    /** Switches the whole app; open screens are redrawn in the new language. */
    public static void apply(@NonNull Context context, int index) {
        String code = context.getResources().getStringArray(R.array.language_codes)[index];
        if (!code.equals(locale(context).getLanguage())) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code));
        }
    }

    /** For dates, so they match the texts around them. */
    @NonNull
    public static Locale locale(@NonNull Context context) {
        return context.getResources().getConfiguration().getLocales().get(0);
    }
}
