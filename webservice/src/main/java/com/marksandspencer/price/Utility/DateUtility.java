package com.marksandspencer.price.Utility;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DateUtility {

    private static final String DATE_FORMAT = "dd/M/yyyy";

    public static String isDateValidFormat(String startDate, String endDate) {
        StringBuilder validateMsg = new StringBuilder();
        if ((startDate != null && !startDate.isEmpty()) && (endDate != null && !endDate.isEmpty())) {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
            sdf.setLenient(false);
            List<String> datesToValidated = new ArrayList<>(Arrays.asList(startDate, endDate));
            for (String date : datesToValidated) {
                try {
                    sdf.parse(date);
                } catch (ParseException e) {
                    validateMsg.append(date + " ");
                }
            }
        }
        return validateMsg.toString();
    }
}
