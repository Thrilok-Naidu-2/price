package com.marksandspencer.extractor.logging;

import org.slf4j.MDC;

public class MdcUtils {

    private MdcUtils() {
        /*constructor*/
    }
    /**
     * When null value is put in MDC it does not appear in the log by default.
     * This method ensures that it appears with empty value to express the intent that we wanted to add the value but could not retrieve it.
     */

    public static void setMdc(String key, String value) {
        MDC.put(key, value != null ? value : "");
    }

    public static void clearMdc() {
        MDC.clear();
    }

}
