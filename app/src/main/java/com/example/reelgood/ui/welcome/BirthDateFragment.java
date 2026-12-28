package com.example.reelgood.ui.welcome;

import android.os.Bundle;
import android.view.View;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.reelgood.R;

import java.text.DateFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;

/** Welcome screen 3: birth date on month / day / year wheels. */
public class BirthDateFragment extends BaseWelcomeFragment {

    private static final int OLDEST = 110;
    private static final int MONTHS = 12;

    private NumberPicker month;
    private NumberPicker day;
    private NumberPicker year;

    public BirthDateFragment() {
        super(R.layout.fragment_welcome_birth);
    }

    @NonNull
    @Override
    protected WelcomeStep getStep() {
        return WelcomeStep.BIRTH_DATE;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        month = view.findViewById(R.id.birth_month);
        day = view.findViewById(R.id.birth_day);
        year = view.findViewById(R.id.birth_year);

        LocalDate date = viewModel.getBirthDate();
        int lastYear = LocalDate.now().getYear() - 1;
        setUp(year, lastYear - OLDEST, lastYear, date.getYear());
        setUp(month, 1, MONTHS, date.getMonthValue());
        month.setDisplayedValues(Arrays.copyOf(
                DateFormatSymbols.getInstance().getShortMonths(), MONTHS));
        setUp(day, 1, date.lengthOfMonth(), date.getDayOfMonth());
        year.setWrapSelectorWheel(false);
    }

    private void setUp(@NonNull NumberPicker wheel, int min, int max, int value) {
        wheel.setMinValue(min);
        wheel.setMaxValue(max);
        wheel.setValue(value);
        wheel.setOnValueChangedListener((picker, oldValue, newValue) -> onDateChanged());
    }

    /** Keeps the day valid, e.g. 31 becomes 30 (or 28/29) when the month changes. */
    private void onDateChanged() {
        int lastDay = YearMonth.of(year.getValue(), month.getValue()).lengthOfMonth();
        if (day.getMaxValue() != lastDay) {
            day.setMaxValue(lastDay);
        }
        viewModel.setBirthDate(
                LocalDate.of(year.getValue(), month.getValue(), day.getValue()));
    }
}
