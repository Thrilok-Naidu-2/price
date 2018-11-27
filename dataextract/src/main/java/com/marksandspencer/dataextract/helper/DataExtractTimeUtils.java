package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.springframework.util.Assert.notNull;

public class DataExtractTimeUtils {

    private final ParallelExtractProcessingConfig processingConfig;

    public DataExtractTimeUtils(final ParallelExtractProcessingConfig processingConfig) {
        this.processingConfig = processingConfig;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(processingConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(Instant createdAt) {
        if (createdAt == null) {
            return null;
        }

        return createdAt.plus(processingConfig.getExtractInterval(), ChronoUnit.HOURS);
    }

    public boolean hasExpired(DataExtractStatus dataExtractStatus) {
        notNull(dataExtractStatus.getExtractTime());

        Instant currentTime = getCurrentTime();

        int expiryTime = dataExtractStatus.isPriceListByStartDate() ? processingConfig.getPriceListByStartDateExtractInterval() : processingConfig.getExtractInterval();

        return ChronoUnit.HOURS.between(dataExtractStatus.getExtractTime(), currentTime) >=  expiryTime;
    }

    public static boolean isValidDate(final String sinceUpdatedRegex) {
        if (isEmpty(sinceUpdatedRegex)) {
            return false;
        }
        try {
            DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(sinceUpdatedRegex);
        } catch (DateTimeParseException dateTimeException) {
            return false;
        }
        return true;
    }
}
