package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.helper.FailSafeTask;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class FailSafeDataExtractStatusHelper {

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractStatusHelper statusHelper;

    private final FailSafeProcessor failSafeProcessor;

    public FailSafeDataExtractStatusHelper(DataExtractStatusHelper statusHelper, FailSafeProcessor failSafeProcessor) {
        this.statusHelper = statusHelper;
        this.failSafeProcessor = failSafeProcessor;
    }

    /**
     * Attempts to save the status but ignores any kind of exception in case of failure.
     * Should be used only when trying to save the state for a previous error
     * and therefore enough to report the original error.
     */
    public void setExtractionStatusIgnoreError(ExtractStatus status) {
        try {
            statusHelper.setExtractionStatus(status);
        } catch (Throwable throwable) {
            logger.warn("Failed to set extract status to `" + status, throwable);
        }
    }

    public void setExtractStatusRetryIfFails(final ExtractStatus status) {
        failSafeProcessor.execTaskRetryIfFails(new FailSafeTask() {
            @Override
            public void execute() {
                statusHelper.setExtractionStatus(status);
            }

            @Override
            public String getWarnMessage() {
                return getFailureMessage(status);
            }

            @Override
            public String getErrMessage() {
                return getFailureMessage(status);
            }
        });
    }

    private String getFailureMessage(ExtractStatus status) {
        return "Failed to set extract status to '" + status + "'";
    }
}
