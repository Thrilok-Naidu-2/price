package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.service.impl.ParallelDataextractServiceImpl;
import com.marksandspencer.utils.serverless.domain.ContainerResource;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.domain.SecurityContext;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.MDC;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.Executor;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ParallelDataextractServiceTest {

    @Mock
    private DataExtractStatusHelper statusHelper;

    @Mock
    private DataExtractHelper dataExtractHelper;

    @Mock
    private KubernetesParameters kubernetesParameters;

    @Mock
    private KubernetesPodService kubernetesPodService;

    @Mock
    private Executor executor;

    @InjectMocks
    private ParallelDataextractServiceImpl parallelDataextractService;

    private static final String URL = "api/prices/v1/dataextract/retail?nodeId=1000";

    private static final String EXTRACT_NAME = "parallelPriceList";

    private static final String statusId = "1000";

    private static final Instant START_TIMESTAMP = Instant.now().minus(1, ChronoUnit.DAYS);

    private static final String NAME_DUMMY = "";

    private static final String X_TRANSACTION_ID = "x-transaction-id";

    PriceRequest priceRequest;

    DataExtractStatus dataExtractStatus;

    private String transactionId = "aee92398485323e43o";

    @BeforeEach
    public void setUp() {
        priceRequest = new PriceRequest();
        dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, START_TIMESTAMP, null, null, START_TIMESTAMP, transactionId);
    }

    @Test
    public void shouldStartNewExtractIfNeedNewExtract() {

        ((ParallelDataextractServiceImpl) parallelDataextractService).setAppUuidKey(X_TRANSACTION_ID);

        MDC.put(X_TRANSACTION_ID, transactionId);

        givenPriceRequest();

        mockCommonBehaviour();

        mockKubernetesParameters();

        mockNeedNewExtractTrue();

        whenExtractData();

        thenAssertNewExtractIsStartedAndKubernetesContainerIsInvoked();

        MDC.remove(X_TRANSACTION_ID);
    }

    @Test
    public void shouldNotStartNewExtractIfDoesNotNeedNewExtract() {

        givenPriceRequest();

        mockCommonBehaviour();

        mockNeedNewExtractFalse();

        mockFailedExtract(false);

        whenExtractData();

        thenAssertKubernetesContainerIsNotInvoked();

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
        mockKubernetesParameters();

        mockNeedNewExtractFalse();

        mockFailedExtract(true);

        whenExtractData();

        thenAssertExtractIsRestarted();
    }

    private void givenPriceRequest() {
        priceRequest.setUrl(URL);
    }

    private void mockCommonBehaviour() {
        when(statusHelper.getDataExtractStatusByRequestUrl(URL)).thenReturn(dataExtractStatus);
        when(statusHelper.setExtractionStatusByUrl(any(), any(), anyString(), any())).thenReturn(dataExtractStatus);
        when(statusHelper.setExtractionStatusByUrl(any(), any(), any(DataExtractStatus.class), any())).thenReturn(dataExtractStatus);
        dataExtractStatus.setId(statusId);
        when(dataExtractHelper.populateDataExtractVariables(priceRequest, dataExtractStatus.getId(), X_TRANSACTION_ID, transactionId)).thenReturn(new DynamicPodAppProperties());
    }

    private void mockKubernetesParameters() {
        when(kubernetesParameters.getConfigFileName()).thenReturn("");
        when(kubernetesParameters.getPodName()).thenReturn("");
        when(kubernetesParameters.getNamespace()).thenReturn("");
        when(kubernetesParameters.getService()).thenReturn("");
        when(kubernetesParameters.getImage()).thenReturn("");
        when(kubernetesParameters.getConfigFileLocation()).thenReturn("");
        when(kubernetesParameters.getResourceRequest()).thenReturn(new ContainerResource("", ""));
        when(kubernetesParameters.getResourceLimit()).thenReturn(new ContainerResource("", ""));
        when(kubernetesParameters.getSecurityContext()).thenReturn(new SecurityContext());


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

    private void thenAssertNewExtractIsStartedAndKubernetesContainerIsInvoked() {
        verify(statusHelper, times(1)).setExtractionStatusByUrl(any(), any(), any(String.class), any());
        verify(kubernetesPodService, times(1)).createKubernetesPod(any(), any(), any(), any());
    }

    private void thenAssertKubernetesContainerIsNotInvoked() {
        verify(statusHelper, never()).setExtractionStatusByUrl(ExtractStatus.STARTED, priceRequest.getUrl(), transactionId, statusId);
        verify(kubernetesPodService, never()).createKubernetesPod(any(), any(), any(), any());
        assertEquals(dataExtractStatus.getExtractStatus(), IN_PROGRESS);
    }

    private void thenAssertExtractIsInProgress() {
        verify(statusHelper, never()).setExtractionStatusByUrl(ExtractStatus.STARTED, priceRequest.getUrl(), transactionId, statusId);
        verify(kubernetesPodService, never()).createKubernetesPod(any(), any(), any(), any());
        assertEquals(dataExtractStatus.getExtractStatus(), IN_PROGRESS);
    }

    private void thenAssertExtractIsRestarted() {
        verify(statusHelper, times(1)).setExtractionStatusByUrl(any(), any(), any(DataExtractStatus.class), any());
        verify(kubernetesPodService, times(1)).createKubernetesPod(any(), any(), any(), any());
        assertEquals(dataExtractStatus.getExtractStatus(), RESTARTED);
    }

}
