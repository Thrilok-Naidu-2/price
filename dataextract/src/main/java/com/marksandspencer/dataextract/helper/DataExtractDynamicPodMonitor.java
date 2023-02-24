package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

public class DataExtractDynamicPodMonitor implements Runnable {

    private static Logger logger = LoggerFactory.getLogger(DataExtractDynamicPodMonitor.class);

    private DataExtractStatusHelper dataExtractStatusHelper;

    private DataExtractStatus dataExtractStatus;

    private int dataExtractStatusCheckInterval;

    private String transactionIdKey;

    private String transactionId;

    public DataExtractDynamicPodMonitor(DataExtractStatusHelper dataExtractStatusHelper, DataExtractStatus dataExtractStatus,
                                        int dataExtractStatusCheckInterval, String transactionIdKey, String transactionId) {
        this.dataExtractStatusHelper = dataExtractStatusHelper;
        this.dataExtractStatus = dataExtractStatus;
        this.dataExtractStatusCheckInterval = dataExtractStatusCheckInterval;
        this.transactionIdKey = transactionIdKey;
        this.transactionId = transactionId;
    }

    /**
     * When an object implementing interface <code>Runnable</code> is used
     * to create a thread, starting the thread causes the object's
     * <code>run</code> method to be called in that separately executing
     * thread.
     *
     * <p>The general contract of the method <code>run</code> is that it may
     * take any action whatsoever.</p>
     *
     * @see Thread#run()
     */
    @Override
    public void run() {

        /** Thread to asynchronously monitor the creation of pod and act accordingly **/
        try {
            MDC.put(this.transactionIdKey, this.transactionId);
            MDC.put("ExtractUrl", dataExtractStatus.getExtractUrl());
            logger.info("BeforeSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
            try {
                TimeUnit.SECONDS.sleep(dataExtractStatusCheckInterval);
            } catch (InterruptedException exception) {
                logger.error("Exception while waiting for " + exception.getMessage(), exception);
                Thread.currentThread().interrupt();
            }
            logger.info("AfterSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
            DataExtractStatus newDataExtractStatus = dataExtractStatusHelper.getDataExtractStatusByRequestUrl(dataExtractStatus.getExtractUrl());
            if (dataExtractStatusHelper.isDataExtractionRunningOrRestarted(newDataExtractStatus) && dataExtractStatusHelper.isDataExtractFailed(newDataExtractStatus)) {
                dataExtractStatusHelper.logErrorMessage("DataExtract pod is not responding", dataExtractStatus);
            } else {
                logger.info("DataExtract pods is Running");
            }
        } finally {
            MDC.clear();
        }


    }
}
