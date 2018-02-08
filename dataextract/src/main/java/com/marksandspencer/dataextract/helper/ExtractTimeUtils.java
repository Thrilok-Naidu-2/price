package com.marksandspencer.dataextract.helper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.util.Assert.notNull;

public class ExtractTimeUtils {

    private final int extractInterval;

    private final int estimatedTimeToCreateInSec;

    public ExtractTimeUtils(int extractInterval, int estimatedTimeToCreateInSec) {
        this.extractInterval = extractInterval;
        this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(estimatedTimeToCreateInSec, ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(Instant createdAt) {
        if (createdAt == null) {
            return null;
        }

        return createdAt.plus(extractInterval, ChronoUnit.HOURS);
    }

    public boolean hasExpired(Instant extractTime) {
        notNull(extractTime);

        Instant currentTime = getCurrentTime();

        return ChronoUnit.HOURS.between(extractTime, currentTime) >= extractInterval;
    }


}
