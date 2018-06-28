package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractStatusHelper {

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final String extractName;

    public DataExtractStatusHelper(final DataExtractStatusRepository dataExtractStatusRepository, final DataExtractTimeUtils dataExtractTimeUtils, final String extractName) {
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.dataExtractTimeUtils = dataExtractTimeUtils;
        this.extractName = extractName;
    }

    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(extractName);
    }

    public DataExtractStatus getDataExtractStatusByRequestUrl(final String extractUrl) {
        return dataExtractStatusRepository.findByExtractNameAndExtractUrl(extractName , extractUrl );
    }

    public DataExtractStatus setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    public DataExtractStatus setExtractionStatusAzure(final ExtractStatus status, final String urlCheck) {
        DataExtractStatus dataExtractStatus = getDataExtractStatusByRequestUrl(urlCheck);
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null, urlCheck);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(dataExtractTimeUtils.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    public boolean isDataExtractionRunning(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean needNewExtract(final DataExtractStatus dataExtractStatus) {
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
                return hasExpired(dataExtractStatus);
            }
            case FAILED: {
                return true;
            }
            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }
    }

    private boolean hasExpired(final DataExtractStatus dataExtractStatus) {
        return dataExtractTimeUtils.hasExpired(dataExtractStatus.getExtractTime());
    }

    public String getExtractName() {
        return extractName;
    }
}
