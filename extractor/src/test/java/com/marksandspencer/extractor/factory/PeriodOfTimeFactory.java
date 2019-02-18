package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.component.PeriodOfTime;

import java.time.LocalDate;

public class PeriodOfTimeFactory {

    private static final LocalDate START_OF_TIME = LocalDate.parse("2000-01-01");

    private static final LocalDate END_OF_TIME = LocalDate.parse("9999-12-31");

    public static PeriodOfTime buildPeriodOfTimeFromStartOfTime(final LocalDate endDate) {
        return new PeriodOfTime(START_OF_TIME, endDate);
    }

    public static PeriodOfTime buildPeriodOfTimeUntilEndOfTime(final LocalDate fromDate) {
        return new PeriodOfTime(fromDate, END_OF_TIME);
    }

}
