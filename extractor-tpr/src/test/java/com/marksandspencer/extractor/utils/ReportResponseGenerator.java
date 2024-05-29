package com.marksandspencer.extractor.utils;

import com.github.fge.jsonschema.core.report.ProcessingReport;

public class ReportResponseGenerator {

    public static String getReportResponse(final ProcessingReport result) {
        final String[] resultString = {""};

        result.iterator().forEachRemaining(processingMessage -> resultString[0] = resultString[0].concat(processingMessage.getMessage().concat("\n")));

        return resultString[0];
    }
}
