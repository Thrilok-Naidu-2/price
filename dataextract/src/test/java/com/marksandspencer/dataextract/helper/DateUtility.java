package com.marksandspencer.dataextract.helper;

import org.joda.time.LocalDate;

import java.util.Date;

public class DateUtility {

    public static Date getYesterday() {
        return LocalDate.now().minusDays(1).toDate();
    }
}

