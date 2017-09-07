package com.marksandspencer.helper.date;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class DateUtils {
    private static DateTimeFormatter LOCAL_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    public static LocalDate parseStringIntoLocalDate(final String string) {
        return LocalDate.parse(string, LOCAL_DATE_FORMAT);
    }

    public static boolean compareTimestamp(Instant currentTimestamp, Instant newTimestamp) {
        return currentTimestamp == null || (newTimestamp != null && newTimestamp.isAfter(currentTimestamp));
    }

    public static Instant parseLocalDateToInstant(LocalDate localDate) {
        return localDate.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
    }

}
