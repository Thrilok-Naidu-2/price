package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.IOException;
import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static com.marksandspencer.dataextract.configuration.Constant.RETAIL;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractServiceTest {

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private DataExtractStatus newDataExtractStatus;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @Mock
    private DataExtractorAsync asyncExtractor;

    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    private static final String BP_SALES_ORG = "6000";

    private static final String PRICE_LIST_21 = "21";

    private static final String EXTRACT_NAME = "extractName";

    @Test
    public void shouldStartNewRetailExtractIfNeedNewExtract() throws IOException {
        when(statusHelper.setExtractionStatusStarted(STARTED, RETAIL)).thenReturn(newDataExtractStatus);
        when(statusHelper.getDataExtractStatus()).thenReturn(dataExtractStatus);
        when(statusHelper.needNewExtract(dataExtractStatus)).thenReturn(true);
        when(statusHelper.setExtractionStatus(STARTED)).thenReturn(newDataExtractStatus);

        DataExtractStatus returnedStatus = dataExtractService.extractDataBySalesOrg(BP_SALES_ORG, PRICE_LIST_21, RETAIL);

        InOrder inOrder = inOrder(statusHelper, asyncExtractor);
        inOrder.verify(statusHelper).setExtractionStatusStarted(STARTED, RETAIL);
        inOrder.verify(asyncExtractor).startDataExtractForSalesOrgAndPriceListAsync(BP_SALES_ORG, PRICE_LIST_21, RETAIL);

        assertEquals(newDataExtractStatus, returnedStatus);
    }

    @Test
    public void shouldNotStartNewRetailExtractIfDoesNotNeedNewExtract() throws IOException {
        final DataExtractStatus status = new DataExtractStatus(EXTRACT_NAME, Instant.now(), COMPLETED);
        final DataExtractStatus expectedStatus = cloneStatus(status);

        when(statusHelper.getDataExtractStatus()).thenReturn(status);
        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(false);

        DataExtractStatus returnedStatus = dataExtractService.extractDataBySalesOrg(BP_SALES_ORG, PRICE_LIST_21, RETAIL);

        assertEquals(expectedStatus, returnedStatus);

        verify(statusHelper, never()).setExtractionStatus(STARTED);
        verify(asyncExtractor, never()).startDataExtractForSalesOrgAndPriceListAsync(anyString(), anyString(), anyString());
    }


    @Test
    public void shouldSetStatusToInProgressIfRetailExtractAlreadyRunning() throws IOException {
        final DataExtractStatus status = new DataExtractStatus(EXTRACT_NAME, Instant.now(), STARTED);
        final DataExtractStatus expectedStatus = cloneStatus(status);
        expectedStatus.setExtractStatus(IN_PROGRESS);

        when(statusHelper.getDataExtractStatus()).thenReturn(status);
        when(statusHelper.needNewExtract(status)).thenReturn(false);
        when(statusHelper.isDataExtractionRunning(status)).thenReturn(true);

        DataExtractStatus returnedStatus = dataExtractService.extractDataBySalesOrg(BP_SALES_ORG, PRICE_LIST_21, RETAIL);

        assertEquals(expectedStatus, returnedStatus);

        verify(statusHelper, never()).setExtractionStatus(STARTED);
        verify(asyncExtractor, never()).startDataExtractForSalesOrgAndPriceListAsync(anyString(), anyString(), anyString());

    }

    private DataExtractStatus cloneStatus(DataExtractStatus status) {
        return new DataExtractStatus(status.getExtractName(), status.getExtractTime(), status.getExtractStatus());
    }

}