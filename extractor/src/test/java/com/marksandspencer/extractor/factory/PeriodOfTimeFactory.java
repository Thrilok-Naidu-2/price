package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.component.PeriodOfTime;

import java.time.LocalDate;

public class PeriodOfTimeFactory {

    private static final LocalDate START_OF_TIME = LocalDate.parse("2000-01-01");

    private static final LocalDate END_OF_TIME = LocalDate.parse("9999-12-31");

    public static PeriodOfTime buildPeriodOfTimeFromStartOfTime(final LocalDate toDate) {
        return buildPeriodOfTime(START_OF_TIME, toDate);
    }

    public static PeriodOfTime buildPeriodOfTimeUntilEndOfTime(final LocalDate fromDate) {
        return buildPeriodOfTime(fromDate, END_OF_TIME);
    }

    public static PeriodOfTime buildPeriodOfTime(final LocalDate fromDate, final LocalDate toDate) {
        return new PeriodOfTime(fromDate, toDate);
    }

}
