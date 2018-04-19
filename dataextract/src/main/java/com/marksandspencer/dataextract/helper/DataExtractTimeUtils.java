package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ProcessingConfig;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.util.Assert.notNull;

public class DataExtractTimeUtils {

    private final ProcessingConfig processingConfig;

    public DataExtractTimeUtils(final ProcessingConfig processingConfig) {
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

    public boolean hasExpired(Instant extractTime) {
        notNull(extractTime);

        Instant currentTime = getCurrentTime();

        return ChronoUnit.HOURS.between(extractTime, currentTime) >= processingConfig.getExtractInterval();
    }
}
