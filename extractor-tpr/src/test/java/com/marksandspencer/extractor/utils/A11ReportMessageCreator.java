package com.marksandspencer.extractor.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.A11Report;
import com.marksandspencer.utils.files.FileUtils;

import java.io.IOException;

public class A11ReportMessageCreator {

    private static final String A11_SAMPLE_JSON = "A11Report-msg.json";

    private static final String A11_SAMPLE_JSON_WITH_INVALID_PROMOTION = "A11Report-withInvalidPromotion-msg.json";


    public static String createBareMinimumA11ReportMsgJson() {
        return FileUtils.readFile(A11_SAMPLE_JSON);
    }

    public static A11Report createBareMinimumA11ReportMsg() throws IOException {
        String json = FileUtils.readFile(A11_SAMPLE_JSON);
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(json, A11Report.class);
    }

    public static A11Report createBareMinimumA11ReportMsgWithInvalidPromotions() throws IOException {
        String json = FileUtils.readFile(A11_SAMPLE_JSON_WITH_INVALID_PROMOTION);
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(json, A11Report.class);
    }
}
