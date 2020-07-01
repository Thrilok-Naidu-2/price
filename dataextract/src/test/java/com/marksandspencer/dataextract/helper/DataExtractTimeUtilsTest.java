package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Data Extract Time Utils Test")
public class DataExtractTimeUtilsTest {

    private static final int EXTRACT_INTERVAL = 5;

    public static final int TIME_TO_CREATE_SEC = 75;

    private static final String INVALID_DATE = "2017-10-23T00:00";

    private static final String VALID_DATE = "2017-11-08T15:01:45.000Z";

    private static final String VALID_DATE1 = "2017-11-08";

    private static final String NAME_DUMMY = "";

    DataExtractStatus dataExtractStatus = new DataExtractStatus(null, null, null, null, null, null);

    @Mock
    ParallelExtractProcessingConfig processingConfig;

    @InjectMocks
    private DataExtractTimeUtils dataExtractTimeUtils;

    @BeforeEach
    public void setup() {
        when(processingConfig.getExtractInterval()).thenReturn(EXTRACT_INTERVAL);
        when(processingConfig.getEstimatedTimeToCreateInSec()).thenReturn(TIME_TO_CREATE_SEC);
    }

    @Test
    @DisplayName("Get Expected Time")
    public void getExpectedTime() {
        Instant startedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Instant expectedTime = dataExtractTimeUtils.getExpectedTime(startedAt);
        assertEquals(TIME_TO_CREATE_SEC, ChronoUnit.SECONDS.between(startedAt, expectedTime));
    }

    @Test
    @DisplayName("Get Expiry Time")
    public void getExpiryTime() {
        Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        dataExtractStatus.setExtractTime(createdAt);
        Instant expiryTime = dataExtractTimeUtils.getExpiryTime(dataExtractStatus, NAME_DUMMY);
        assertEquals(EXTRACT_INTERVAL, ChronoUnit.HOURS.between(createdAt, expiryTime));
    }

    @Test
    @DisplayName("Has Expired If Elapsed Time More Then Extract Interval")
    public void hasExpiredIfElapsedTimeMoreThenExtractInterval() {
        Instant currentTime = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).minus(1, ChronoUnit.SECONDS);
        dataExtractStatus.setExtractTime(extractTime);
        boolean hasExpired = dataExtractTimeUtils.hasExpired(dataExtractStatus, NAME_DUMMY);
        assertTrue(hasExpired);
    }

    @Test
    @DisplayName("Has Expired If Elapsed Time Equal To Extract Interval")
    public void hasExpiredIfElapsedTimeEqualToExtractInterval() {
        Instant currentTime = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS);
        dataExtractStatus.setExtractTime(extractTime);
        boolean hasExpired = dataExtractTimeUtils.hasExpired(dataExtractStatus, NAME_DUMMY);
        assertTrue(hasExpired);
    }

    @Test
    @DisplayName("Has Not Expired If Elapsed Time Less Then Extract Interval")
    public void hasNotExpiredIfElapsedTimeLessThenExtractInterval() {
        Instant currentTime = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Instant extractTime = currentTime.minus(EXTRACT_INTERVAL, ChronoUnit.HOURS).plus(1, ChronoUnit.SECONDS);
        dataExtractStatus.setExtractTime(extractTime);
        boolean hasExpired = dataExtractTimeUtils.hasExpired(dataExtractStatus, NAME_DUMMY);
        assertFalse(hasExpired);
    }

    @Test
    @DisplayName("Is Invalid Date")
    public void isInvalidDate() throws Exception {
        assertFalse(DataExtractTimeUtils.isValidDate(INVALID_DATE));
    }

    @Test
    @DisplayName("Is Valid Date")
    public void isValidDate() throws Exception {
        assertTrue(DataExtractTimeUtils.isValidDate(VALID_DATE));
    }

    @Test
    @DisplayName("Is Invalid Date Value")
    public void isInvalidDateValue() throws Exception {
        assertFalse(DataExtractTimeUtils.isValidDateValue(INVALID_DATE));
    }

    @Test
    @DisplayName("Is Valid Date Value")
    public void isValidDateValue() throws Exception {
        assertTrue(DataExtractTimeUtils.isValidDateValue(VALID_DATE1));
    }
}
