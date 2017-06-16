package com.marksandspencer.price.utility;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtility {

    public static boolean isDateValidFormat(final String date) {
        boolean valid = true;
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern(""
                + "[yyyy/MM/dd HH:mm:ss.SSSSSS]"
                + "[dd/M/yyyy HH:mm:ss.SSSSSS]"
                + "[yyyy-MM-dd'T'HH:mm:ss'Z']"
                + "[yyyy-MM-dd'T'HH:mm:ss.SSS[ Z]]");
        try {
            LocalDateTime.parse(date, formatter);
        } catch (DateTimeException e) {
            valid = false;
        }
        return valid;
    }
}
