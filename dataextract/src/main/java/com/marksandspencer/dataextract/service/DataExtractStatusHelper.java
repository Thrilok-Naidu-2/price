package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractStatusHelper {

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final ParallelExtractProcessingConfig parallelExtractProcessingConfig;

    private final String extractName;

    private final String dataextractExtension = ".json";

    private final String zippedDataextractExtension = ".json.gz";

    private final String parallelExtractName = "extract-";

    private final String separator = "-";

    Logger logger = LoggerFactory.getLogger(DataExtractStatusHelper.class);

    public DataExtractStatusHelper(final DataExtractStatusRepository dataExtractStatusRepository, final DataExtractTimeUtils dataExtractTimeUtils, final String extractName, final ParallelExtractProcessingConfig parallelExtractProcessingConfig) {
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.dataExtractTimeUtils = dataExtractTimeUtils;
        this.extractName = extractName;
        this.parallelExtractProcessingConfig = parallelExtractProcessingConfig;
    }

    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(extractName);
    }

    public DataExtractStatus getDataExtractStatusByRequestUrl(final String extractUrl) {
        return dataExtractStatusRepository.findByExtractNameAndExtractUrl(extractName , extractUrl );
    }

    public DataExtractStatus setExtractionStatus(final ExtractStatus status, final String transactionId) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, null, null, transactionId);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String transactionId, String nodeId) {
        final String blobName = getBlobName(getCurrentTimestampAsString(), nodeId, transactionId, dataextractExtension);
        final String zippedBlobName = getBlobName(getCurrentTimestampAsString(), nodeId, transactionId, zippedDataextractExtension);
        return setExtractionStatusByUrl(status, urlCheck, blobName, zippedBlobName, transactionId);
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final DataExtractStatus previousDataExtractStatus, final String transactionId) {
        return setExtractionStatusByUrl(status, urlCheck, previousDataExtractStatus.getBlobName(), previousDataExtractStatus.getZippedBlobName(), transactionId);
    }

    public DataExtractStatus setExtractionStatusByUrl(final ExtractStatus status, final String urlCheck, final String blobName, final String zippedBlobName, final String transactionId) {
        DataExtractStatus dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, urlCheck, null, transactionId);
        }
        setExtractValues(dataExtractStatus, status, blobName, zippedBlobName, transactionId);

        try {
            dataExtractStatusRepository.save(dataExtractStatus);
        } catch (DuplicateKeyException ex) {
            dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
            setExtractValues(dataExtractStatus, status, blobName, zippedBlobName, transactionId);
            dataExtractStatusRepository.save(dataExtractStatus);
        }

        return dataExtractStatus;
    }

    private void setExtractValues(DataExtractStatus dataExtractStatus, ExtractStatus status, String blobName, String zippedBlobName, String transactionId) {
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatus.setTransactionId(transactionId);
    }

    private String getBlobName(final String timestamp, final String nodeId, final String transactionId, final String extension) {
        return parallelExtractName + nodeId + separator + timestamp + separator + transactionId + extension;
    }

    public boolean isDataExtractionRunning(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean isDataExtractionRunningOrRestarted(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus() || RESTARTED == dataExtractStatus.getExtractStatus());
    }

    public boolean isDataExtractFailed(final DataExtractStatus dataExtractStatus) {
        return isOldDataExtractHeartbeat(dataExtractStatus) && isOldDataExtractTime(dataExtractStatus);
    }

    public boolean needNewExtract(final DataExtractStatus dataExtractStatus, final String nameExtract) {
        if (dataExtractStatus == null) {
            return true;
        }

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED:
            case IN_PROGRESS: {
                return false;
            }
            case COMPLETED: {
                return hasExpired(dataExtractStatus, nameExtract);
            }
            case FAILED: {
                return true;
            }
            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }
    }

    private boolean hasExpired(final DataExtractStatus dataExtractStatus, final String nameExtract) {
        return dataExtractTimeUtils.hasExpired(dataExtractStatus, nameExtract);
    }

    public String getExtractName() {
        return extractName;
    }

    private String getCurrentTimestampAsString() {
        final LocalDateTime localDateTime =  LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS"));
    }

    private boolean isOldDataExtractTime(final DataExtractStatus dataExtractStatus) {
        return !isDataExtractWithExtractTime(dataExtractStatus) || isOldTime(dataExtractStatus.getExtractTime());
    }

    private boolean isOldDataExtractHeartbeat(final DataExtractStatus dataExtractStatus) {
        return !isDataExtractWithHeartbeat(dataExtractStatus) || isOldTime(dataExtractStatus.getHeartbeat());
    }

    private boolean isDataExtractWithHeartbeat(final DataExtractStatus dataExtractStatus) {
        if (dataExtractStatus.getHeartbeat() != null) {
            return true;
        } else {
            logger.info("isDataExtractWithHeartbeat check failed as Heartbeat is null");
            return false;
        }
    }

    private boolean isDataExtractWithExtractTime(final DataExtractStatus dataExtractStatus) {
        if (dataExtractStatus.getExtractTime() != null) {
            return true;
        } else {
            logger.info("isDataExtractWithExtractTime check as failed dataExtractStatus.getExtractTime() is null");
            return false;
        }
    }

    private boolean isOldTime(final Instant time) {
        final Instant currentTime = dataExtractTimeUtils.getCurrentTime();
        final long ageInSeconds = Duration.between(time, currentTime).getSeconds();
        if (ageInSeconds > parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec()) {
            logger.info("isOldTime check failed as it has been " + ageInSeconds + " seconds since heartbeat was updated");
            return true;
        } else {
            return false;
        }
    }

    public void logErrorMessage(String error, DataExtractStatus dataExtractStatus) {
        logger.error(error + " Extract Url: " + dataExtractStatus.getExtractUrl());
    }

}
