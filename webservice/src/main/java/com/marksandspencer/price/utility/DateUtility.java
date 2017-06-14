package com.marksandspencer.price.utility;

import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;

public class DateUtility {

    private static final String DATE_FORMAT = "dd/M/yyyy";

    public static boolean isDateValidFormat(final String date) {
        boolean valid = true;
        if (date != null && StringUtils.isNotEmpty(date)) {
        final SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        sdf.setLenient(false);
            try {
                sdf.parse(date);
            } catch (ParseException e) {
                valid = false;
            }
        return valid;
        } else {
            return valid;
        }
      }
}
