package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractStatusHelperTest {

    private static final Instant EXTRACT_TIME = Instant.now();

    private static final String EXTRACT_NAME = "extractName1";

    private static final String EXTRACT_URL = "/api/prices/v1/dataextract/price";

    private static final Map ACI_VARIABLES = new HashMap<String, String>();

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private DataExtractTimeUtils extractTimeUtils;

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private AciHelper aciHelper;

    @Mock
    private ParallelExtractProcessingConfig parallelExtractProcessingConfig;

    @Mock
    private AciVariables aciVariables;

    private DataExtractStatusHelper dataExtractStatusHelper;

    private String transactionId = "ee234847m89f";

    @Before
    public void setup() {
        dataExtractStatusHelper = new DataExtractStatusHelper(dataExtractStatusRepository, extractTimeUtils, EXTRACT_NAME, parallelExtractProcessingConfig);
        dataExtractStatusHelper.setAciHelper(aciHelper);
        ACI_VARIABLES.put("transactionId", transactionId);
    }

    @Test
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
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatus() throws InterruptedException {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(null);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);
        when(aciHelper.getAciVariables()).thenReturn(aciVariables);
        when(aciVariables.getEnvironmentVariables()).thenReturn(ACI_VARIABLES);


        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatus(IN_PROGRESS, transactionId);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(EXTRACT_TIME, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, null, EXTRACT_TIME, transactionId)));
    }

    @Test
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatusByUrl() throws InterruptedException {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME , EXTRACT_URL)).thenReturn(null);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);
        when(aciHelper.getAciVariables()).thenReturn(aciVariables);
        when(aciVariables.getEnvironmentVariables()).thenReturn(ACI_VARIABLES);

        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatusByUrl(IN_PROGRESS, EXTRACT_URL, transactionId);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(EXTRACT_TIME, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId)));
    }

    @Test
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatusByUrl() {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME , EXTRACT_URL)).thenReturn(dataExtractStatus);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);

        dataExtractStatusHelper.setExtractionStatusByUrl(COMPLETED , EXTRACT_URL, transactionId);

        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus).setExtractTime(EXTRACT_TIME);
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, transactionId);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, transactionId);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, transactionId);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningBeforeFirstExtract() {

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(null);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNeedNewExtractAtFirstTime() {

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(null);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL, EXTRACT_TIME, transactionId);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        when(extractTimeUtils.hasExpired(EXTRACT_TIME)).thenReturn(true);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL, EXTRACT_TIME, transactionId);
        when(extractTimeUtils.hasExpired(EXTRACT_TIME)).thenReturn(false);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfJustStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL, EXTRACT_TIME, transactionId);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldFailExtractWithOldHeartbeat() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() + 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);

        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);

        assertTrue(hasFailed);
    }

    @Test
    public void shouldNotFailExtractWithRecentHeartbeat() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, EXTRACT_TIME, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() - 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);

        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);

        assertFalse(hasFailed);
    }

    @Test
    public void shouldFailExtractWithoutHeartbeatAfterInterval() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, null, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() + 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);

        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);

        assertTrue(hasFailed);
    }

    @Test
    public void shouldNotFailExtractImmediatelyAfterStarting() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL, null, transactionId);
        final Instant futureTime = EXTRACT_TIME.plus(parallelExtractProcessingConfig.getMaxHeartbeatAgeInSec() - 1, ChronoUnit.SECONDS);
        when(extractTimeUtils.getCurrentTime()).thenReturn(futureTime);

        final boolean hasFailed = dataExtractStatusHelper.isDataExtractFailed(dataExtractStatus);

        assertFalse(hasFailed);
    }

}