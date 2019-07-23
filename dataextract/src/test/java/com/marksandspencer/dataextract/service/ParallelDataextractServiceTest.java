package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.service.impl.ParallelDataextractServiceImpl;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.slf4j.MDC;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;

@RunWith(MockitoJUnitRunner.class)
public class ParallelDataextractServiceTest {

    @Mock
    private  DataExtractStatusHelper statusHelper;

    @Mock
    private  AciService aciService;

    @Mock
    private  AzureParameters azureParameters;

    @Mock
    private AciHelper aciHelper;

    @Mock
    private  DataExtractHelper dataExtractHelper;

    @Mock
    private KubernetesPodService kubernetesPodService;

    @InjectMocks
    private ParallelDataextractServiceImpl parallelDataextractService;

    private static final String URL = "api/prices/v1/dataextract/retail?nodeId=1000";

    private static final String EXTRACT_NAME = "parallelPriceList";

    private static final String statusId = "1000";

    private static final Instant START_TIMESTAMP = Instant.now().minus(1, ChronoUnit.DAYS);

    private static final String NAME_DUMMY = "";

    private static final String X_TRANSACTION_ID = "x-transaction-id";

    private String invalidTransactionId = "ASDFASDFER&831423@";

    private String invalidTransactionId_1 = "A1CD-E2GH-I3KL-M4OP";

    PriceRequest priceRequest;

    DataExtractStatus dataExtractStatus;

    private String transactionId = "aee92398485323e43o";

    @Before
    public void setUp() {
        priceRequest = new PriceRequest();
        dataExtractStatus = new DataExtractStatus(EXTRACT_NAME , START_TIMESTAMP, null , null, START_TIMESTAMP, transactionId);
    }

    @Test
    public void shouldStartNewExtractIfNeedNewExtract() {

        ((ParallelDataextractServiceImpl) parallelDataextractService).setAppUuidKey(X_TRANSACTION_ID);

        MDC.put(X_TRANSACTION_ID, transactionId);

        givenPriceRequest();

        mockCommonBehaviour();

        mockNeedNewExtractTrue();

        whenExtractData();

        thenAssertNewExtractIsStartedAndAciContainerIsInvoked();

        MDC.remove(X_TRANSACTION_ID);
    }


    @Test
    public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() {

        givenPriceRequest();

        mockCommonBehaviour();

        mockNeedNewExtractFalse();

        mockFailedExtract(false);

        whenExtractData();

        thenAssertAciContainerIsNotInvoked();

    }

    @Test
    public void shouldSetStatusAsInProgressIfExtractIsRunning() {

        givenPriceRequest();

        mockCommonBehaviour();

        mockNeedNewExtractFalse();

        mockFailedExtract(false);

        whenExtractData();

        thenAssertExtractIsInProgress();
    }

    @Test
    public void shouldSetStatusAsRestartedIfExtractHasFailed() {

        ((ParallelDataextractServiceImpl) parallelDataextractService).setAppUuidKey(X_TRANSACTION_ID);

        givenPriceRequest();

        mockCommonBehaviour();

        mockNeedNewExtractFalse();

        mockFailedExtract(true);

        whenExtractData();

        thenAssertExtractIsRestarted();
    }

    @Test
    public void shouldReturnCustomTransactionIdIfValid() {
        ((ParallelDataextractServiceImpl) parallelDataextractService).setAppUuidKey(X_TRANSACTION_ID);
        MDC.put(X_TRANSACTION_ID, transactionId);
        assertTrue(transactionId.equals(parallelDataextractService.generateTransactionId()));
        MDC.remove(X_TRANSACTION_ID);
    }

    @Test
    public void shouldReturnRandomTransactionIdIfNull() {
        ((ParallelDataextractServiceImpl) parallelDataextractService).setAppUuidKey(X_TRANSACTION_ID);
        MDC.put(X_TRANSACTION_ID, null);
        assertNotNull(parallelDataextractService.generateTransactionId());
        MDC.remove(X_TRANSACTION_ID);
    }

    @Test
    public void shouldReturnRandomTransactionIdIfNotValid() {
        ((ParallelDataextractServiceImpl) parallelDataextractService).setAppUuidKey(X_TRANSACTION_ID);
        MDC.put(X_TRANSACTION_ID, invalidTransactionId);
        assertNotNull(parallelDataextractService.generateTransactionId());
        MDC.remove(X_TRANSACTION_ID);
    }

    @Test
    public void shouldReturnLowerCaseTransactionIdIfUpperCase() {
        ((ParallelDataextractServiceImpl) parallelDataextractService).setAppUuidKey(X_TRANSACTION_ID);
        MDC.put(X_TRANSACTION_ID, invalidTransactionId_1);
        assertNotNull(parallelDataextractService.generateTransactionId());
        assertTrue(invalidTransactionId_1.toLowerCase().equals(parallelDataextractService.generateTransactionId()));
        MDC.remove(X_TRANSACTION_ID);
    }

    private void givenPriceRequest() {
        priceRequest.setUrl(URL);
    }

    private void mockCommonBehaviour() {
        when(statusHelper.getDataExtractStatusByRequestUrl(URL)).thenReturn(dataExtractStatus);
        when(statusHelper.setExtractionStatusByUrl(any() , any(), anyString(), any())).thenReturn(dataExtractStatus);
        when(statusHelper.setExtractionStatusByUrl(any() , any(), any(DataExtractStatus.class), any())).thenReturn(dataExtractStatus);
        dataExtractStatus.setId(statusId);
        //when(aciHelper.populateAciVariables(priceRequest , dataExtractStatus.getId())).thenReturn(new AciVariables());
        when(dataExtractHelper.populateDataExtractVariables(priceRequest , dataExtractStatus.getId(), transactionId)).thenReturn(new DataExtractVariables());
    }

    private void mockNeedNewExtractTrue() {
        when(statusHelper.needNewExtract(dataExtractStatus, NAME_DUMMY)).thenReturn(true);
    }

    private void mockNeedNewExtractFalse() {
        when(statusHelper.needNewExtract(dataExtractStatus, NAME_DUMMY)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(dataExtractStatus)).thenReturn(true);
    }

    private void mockFailedExtract(final boolean hasFailed) {
        when(statusHelper.isDataExtractFailed(dataExtractStatus)).thenReturn(hasFailed);

    }

    private void whenExtractData() {
        parallelDataextractService.extractData(priceRequest);
    }

    private void thenAssertNewExtractIsStartedAndAciContainerIsInvoked() {
        verify(statusHelper , times(1) ).setExtractionStatusByUrl(any() , any(), any(String.class), any());
        verify(kubernetesPodService , times(1)).createKubernetesPod( any() , any());
    }

    private void thenAssertAciContainerIsNotInvoked() {
        verify(statusHelper , never()).setExtractionStatusByUrl(ExtractStatus.STARTED , priceRequest.getUrl(), transactionId, statusId);
        verify(kubernetesPodService , never() ).createKubernetesPod( any() , any());
        assertEquals(dataExtractStatus.getExtractStatus() , IN_PROGRESS);
    }

    private void thenAssertExtractIsInProgress() {
        verify(statusHelper , never()).setExtractionStatusByUrl(ExtractStatus.STARTED , priceRequest.getUrl(), transactionId, statusId);
        verify(kubernetesPodService , never() ).createKubernetesPod( any() , any());
        assertEquals(dataExtractStatus.getExtractStatus() , IN_PROGRESS);
    }

    private void thenAssertExtractIsRestarted() {
        verify(statusHelper , times(1) ).setExtractionStatusByUrl(any() , any() , any(DataExtractStatus.class) , any() );
        verify(kubernetesPodService , times(1)).createKubernetesPod( any() , any());
        assertEquals(dataExtractStatus.getExtractStatus() , RESTARTED);
    }

}
