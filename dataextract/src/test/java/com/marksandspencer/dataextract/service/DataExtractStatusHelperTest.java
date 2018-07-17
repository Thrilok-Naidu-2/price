package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;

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

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private DataExtractTimeUtils extractTimeUtils;

    @Mock
    private DataExtractStatus dataExtractStatus;

    private DataExtractStatusHelper dataExtractStatusHelper;

    @Before
    public void setup() {
        dataExtractStatusHelper = new DataExtractStatusHelper(dataExtractStatusRepository, extractTimeUtils, EXTRACT_NAME);
    }

    @Test
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatus() {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);

        dataExtractStatusHelper.setExtractionStatus(COMPLETED);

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

        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatus(IN_PROGRESS);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(EXTRACT_TIME, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, null)));
    }

    @Test
    public void shouldCreateNewStatusIfDoesNotExistWhenSettingStatusByUrl() throws InterruptedException {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME , EXTRACT_URL)).thenReturn(null);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);

        DataExtractStatus dataExtractStatus = dataExtractStatusHelper.setExtractionStatusByUrl(IN_PROGRESS, EXTRACT_URL);

        assertEquals(IN_PROGRESS, dataExtractStatus.getExtractStatus());
        assertEquals(EXTRACT_NAME, dataExtractStatus.getExtractName());
        assertEquals(EXTRACT_TIME, dataExtractStatus.getExtractTime());
        verify(dataExtractStatusRepository).save(eq(new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL)));
    }

    @Test
    public void shouldSetStatusAndTimeForExistingStatusWhenSettingStatusByUrl() {
        when(dataExtractStatusRepository.findByExtractNameAndExtractUrl(EXTRACT_NAME , EXTRACT_URL)).thenReturn(dataExtractStatus);
        when(extractTimeUtils.getCurrentTime()).thenReturn(EXTRACT_TIME);

        dataExtractStatusHelper.setExtractionStatusByUrl(COMPLETED , EXTRACT_URL);

        verify(dataExtractStatus).setExtractStatus(COMPLETED);
        verify(dataExtractStatus).setExtractTime(EXTRACT_TIME);
        verify(dataExtractStatus, never()).setId(anyString());
        verify(dataExtractStatus, never()).setExtractName(anyString());
        verify(dataExtractStatusRepository).save(dataExtractStatus);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL);

        final boolean isRunning = dataExtractStatusHelper.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL);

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
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, FAILED, EXTRACT_URL);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL);
        when(extractTimeUtils.hasExpired(EXTRACT_TIME)).thenReturn(true);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        when(extractTimeUtils.getCurrentTime()).thenReturn(Instant.now());
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, COMPLETED, EXTRACT_URL);
        when(extractTimeUtils.hasExpired(EXTRACT_TIME)).thenReturn(false);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfJustStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, STARTED, EXTRACT_URL);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, EXTRACT_TIME, IN_PROGRESS, EXTRACT_URL);

        final boolean needNewExtract = dataExtractStatusHelper.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

}