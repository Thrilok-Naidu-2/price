package com.marksandspencer.dataextract.helper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class ExtractTimeUtilsTest {

    private static final int EXTRACT_INTERVAL = 5;

    public static final int TIME_TO_CREATE_SEC = 75;

    private ExtractTimeUtils extractTimeUtils;

    @Before
    public void setup() {
        extractTimeUtils = new ExtractTimeUtils(EXTRACT_INTERVAL, TIME_TO_CREATE_SEC);
    }

    @Test
    public void getExpectedTime() {
        Instant startedAt = Instant.now();
        Instant expectedTime = extractTimeUtils.getExpectedTime(startedAt);

        assertEquals(TIME_TO_CREATE_SEC, ChronoUnit.SECONDS.between(startedAt, expectedTime));
    }

    @Test
    public void getExpiryTime() {
        Instant createdAt = Instant.now();
        Instant expiryTime = extractTimeUtils.getExpiryTime(createdAt);

        assertEquals(EXTRACT_INTERVAL, ChronoUnit.HOURS.between(createdAt, expiryTime));
    }

    @Test
    public void hasExpiredIfElapsedTimeMoreThenExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).minus(1, ChronoUnit.SECONDS);

        boolean hasExpired = extractTimeUtils.hasExpired(extractTime);

        assertTrue(hasExpired);
    }

    @Test
    public void hasExpiredIfElapsedTimeEqualToExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS);

        boolean hasExpired = extractTimeUtils.hasExpired(extractTime);

        assertTrue(hasExpired);
    }

    @Test
    public void hasNotExpiredIfElapsedTimeLessThenExtractInterval() {
        Instant currentTime = Instant.now();

        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).plus(1, ChronoUnit.SECONDS);

        boolean hasExpired = extractTimeUtils.hasExpired(extractTime);

        assertFalse(hasExpired);
    }

}