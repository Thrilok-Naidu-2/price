package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Data Extract Status Helper Test")
public class DataExtractStatusHelperTest {

    private static final Instant EXTRACT_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String EXTRACT_NAME = "extractName1";

    private static final String NODE_ID = "10";

    private static final String EXTRACT_URL = "/api/prices/v1/dataextract/price";

    private static final String NAME_DUMMY = "";

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private DataExtractTimeUtils extractTimeUtils;

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private ParallelExtractProcessingConfig parallelExtractProcessingConfig;

    private DataExtractStatusHelper dataExtractStatusHelper;

    private String transactionId = "ee234847m89f";

    @BeforeEach
    public void setup() {
        dataExtractStatusHelper = new DataExtractStatusHelper(dataExtractStatusRepository, extractTimeUtils, EXTRACT_NAME, parallelExtractProcessingConfig);
    }

    @Test
    @DisplayName("Should Set Status And Time For Existing Status When Setting Status")
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatus() {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);
        dataExtractStatusHelper.setExtractionStatus(COMPLETED, transactionId);
        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus).setExtractTime(EXTRACT_TIME);
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    @DisplayName("Should Create New Status If Does Not Exist When Setting Status")
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatus() throws InterruptedException {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(null);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);
        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatus(IN_PROGRESS, transactionId);
        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(EXTRACT_TIME, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, null, EXTRACT_TIME, transactionId)));
    }

    @Test
    @DisplayName("Should Create New Status If Does Not Exist When Setting Status By Url")
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatusByUrl() throws InterruptedException {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME, EXTRACT_URL)).thenReturn(null);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);
        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatusByUrl(IN_PROGRESS, EXTRACT_URL, transactionId, NODE_ID);
        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(EXTRACT_TIME, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId)));
    }

    @Test
    @DisplayName("Should Set Status And Time For Existing Status When Setting Status By Url")
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatusByUrl() {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME, EXTRACT_URL)).thenReturn(dataExtractStatus);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);
        dataExtractStatusHelper.setExtractionStatusByUrl(COMPLETED, EXTRACT_URL, transactionId, NODE_ID);
        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus).setExtractTime(EXTRACT_TIME);
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    @DisplayName("Should Flag As Running When Extract Started")
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);
        assertTrue(isRunning);
    }

    @Test
    @DisplayName("Should Flag As Running When Extract In Progress")
    public void shouldFlagAsRunningWhenExtractInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);
        assertTrue(isRunning);
    }

    @Test
    @DisplayName("Should Not Flag As Running When Extract Completed")
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);
        assertFalse(isRunning);
    }

    @Test
    @DisplayName("Should Not Flag As Running When Extract Failed")
    public void shouldNotFlagAsRunningWhenExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);
        assertFalse(isRunning);
    }

    @Test
    @DisplayName("Should Not Flag As Running Before First Extract")
    public void shouldNotFlagAsRunningBeforeFirstExtract() {
        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(null);
        assertFalse(isRunning);
    }

    @Test
    @DisplayName("Should Need New Extract At First Time")
    public void shouldNeedNewExtractAtFirstTime() {
        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(null, NAME_DUMMY);
        assertTrue(needNewExtract);
    }

    @Test
    @DisplayName("Should Need New Extract When Last Generated Extract Failed")
    public void shouldNeedNewExtractWhenLastGeneratedExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, NAME_DUMMY);
        assertTrue(needNewExtract);
    }

    @Test
    @DisplayName("Should Need New Extract When Last Generated Extract Has Expired")
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        when(extractTimeUtils.hasExpired(dataExtractStatus, NAME_DUMMY)).thenReturn(true);
        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, NAME_DUMMY);
        assertTrue(needNewExtract);
    }

    @Test
    @DisplayName("Should Not Need New Extract When Last Generated Extract Has Not Expired")
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        when(extractTimeUtils.hasExpired(dataExtractStatus, NAME_DUMMY)).thenReturn(false);
        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, NAME_DUMMY);
        assertFalse(needNewExtract);
    }

    @Test
    @DisplayName("Should Not Need New Extract If Just Started")
    public void shouldNotNeedNewExtractIfJustStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, NAME_DUMMY);
        assertFalse(needNewExtract);
    }

    @Test
    @DisplayName("Should Not Need New Extract If In Progress")
    public void shouldNotNeedNewExtractIfInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus, NAME_DUMMY);
        assertFalse(needNewExtract);
    }

    @Test
    @DisplayName("Should Fail Extract With Old Heartbeat")
    public void shouldFailExtractWithOldHeartbeat() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() + 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);
        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);
        assertTrue(hasFailed);
    }

    @Test
    @DisplayName("Should Not Fail Extract With Recent Heartbeat")
    public void shouldNotFailExtractWithRecentHeartbeat() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() - 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);
        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);
        assertFalse(hasFailed);
    }

    @Test
    @DisplayName("Should Fail Extract Without Heartbeat After Interval")
    public void shouldFailExtractWithoutHeartbeatAfterInterval() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, null, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() + 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);
        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);
        assertTrue(hasFailed);
    }

    @Test
    @DisplayName("Should Not Fail Extract Immediately After Starting")
    public void shouldNotFailExtractImmediatelyAfterStarting() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, null, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() - 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);
        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);
        assertFalse(hasFailed);
    }
}
