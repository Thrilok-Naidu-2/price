package com.marksandspencer.price.utility;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DateUtility {

    private static final String DATE_FORMAT = "dd/M/yyyy";

    private static final String INVALID_FORMAT = "Invalid Date Format";

    public static String isDateValidFormat(final String startDate, final String endDate) {
        final StringBuilder validateMsg = new StringBuilder();
        if ((startDate != null && !startDate.isEmpty()) && (endDate != null && !endDate.isEmpty())) {
            final SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
            sdf.setLenient(false);
            final List<String> datesToValidated = new ArrayList<>(Arrays.asList(startDate, endDate));
            for (String date : datesToValidated) {
                try {
                    sdf.parse(date);
                } catch (ParseException e) {
                    validateMsg.append(date + " ");
                }
            }
            if (!validateMsg.toString().isEmpty()) {
                validateMsg.append(INVALID_FORMAT);
            }
        }
        return validateMsg.toString();
    }
}
