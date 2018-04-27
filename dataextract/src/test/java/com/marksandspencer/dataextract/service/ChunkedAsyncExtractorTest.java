package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.ChunkedProcessingConfig;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.DateUtility;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.inOrder;

@RunWith(MockitoJUnitRunner.class)
public class ChunkedAsyncExtractorTest {

    @Mock
    private BlobManager blobManagerJson;

    @Mock
    private FailSafeDataExtractStatusHelper statusHelper;

    @Mock
    private DataExtractUtils dataExtractUtils;

    @Mock
    private Chunker<?> chunker;

    @Mock
    private FailSafeChunkExtractor<?> chunkExtractor;

    @Mock
    private ChunkedProcessingConfig chunkedProcessingConfig;

    @Mock
    private PriceProcessorHelper priceProcessorHelper;

    @InjectMocks
    private ChunkedAsyncExtractor<?> chunkedAsyncExtractor;

    @Mock
    private Pageable chunkRequest1;

    @Mock
    private Pageable chunkRequest2;

    @Mock
    private Pageable chunkRequest3;

    private static final int WAITING_TIME_MS = 300000; //5 MIN

    private static final int SLEEPING_TIME_MS = 5000; // 5 Seconds

    private Date yesterday = DateUtility.getYesterday();

    private List<String> stores = Arrays.asList("1090");

    private List<Pageable> chunkRequests;

    private String chunkFile1 = "chunkFile1";

    private String chunkFile2 = "chunkFile2";

    private String chunkFile3 = "chunkFile3";

    private List<String> chunkExtractFilesInOrder = asList(chunkFile1, chunkFile2, chunkFile3);

    private String mergedExtractFile = "mergedExtractFile";

    private String zippedExtractFile = "zippedExtractFile";

    private static final String PRICELIST_VALUE = "21";

    private static final String SALESORG_VALUE = "6000";

    private static final String PRICELIST = "21";

    @Before
    public void setup() throws ParseException {
        chunkRequests = asList(chunkRequest1, chunkRequest2, chunkRequest3);
    }

    @Test
    public void successfulDataExtract() throws IOException, ParseException, InterruptedException {
        when(priceProcessorHelper.getStoresForPriceList(PRICELIST)).thenReturn(stores);
        defaultSetupForSuccessfulExecution();

        chunkedAsyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG_VALUE, PRICELIST_VALUE);

        assertSuccessForDefaultSetup();
    }

    @Test
    public void noChunkRequested() throws IOException, ParseException, InterruptedException {
        chunkRequests = emptyList();
        chunkExtractFilesInOrder = emptyList();

        when(priceProcessorHelper.getStoresForPriceList(PRICELIST)).thenReturn(stores);
        defaultSetupForSuccessfulExecution();

        chunkedAsyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG_VALUE, PRICELIST_VALUE);

        verify(chunkExtractor, never()).extractChunkRetryIfFails(eq(chunkRequest1), any(ConcurrentHashMap.class), eq(SALESORG_VALUE), eq(PRICELIST_VALUE), eq(yesterday), eq(stores));

        assertSuccessFor(false, true, true, true, true);
    }

    @Test
    public void chunkExtractExceptionIsNotPropagated() throws IOException, ParseException, InterruptedException {
        when(priceProcessorHelper.getStoresForPriceList(PRICELIST)).thenReturn(stores);
        defaultSetupForSuccessfulExecution();

        doThrow(new NullPointerException("Test")).when(chunkExtractor).extractChunkRetryIfFails(eq(chunkRequest2), any(ConcurrentHashMap.class), eq(SALESORG_VALUE), eq(PRICELIST_VALUE), eq(yesterday), eq(stores));

        chunkedAsyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG_VALUE, PRICELIST_VALUE);

        //Error is caught by chunker.verifyAllChunksSucceeded() but it is mocked here out
        assertSuccessForDefaultSetup();
    }

    @Test
    public void verificationExceptionIsPropagated() throws IOException, ParseException, InterruptedException {
        when(priceProcessorHelper.getStoresForPriceList(PRICELIST)).thenReturn(stores);
        defaultSetupForSuccessfulExecution();

        doThrow(new NullPointerException("Test")).when(chunker).verifyAllChunksSucceeded(eq(chunkRequests), any(ConcurrentHashMap.class));

        try {
            chunkedAsyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG_VALUE, PRICELIST_VALUE);
            fail("NoExtractCreatedException is expected");
        } catch (NoExtractCreatedException exception) {
            assertSuccessFor(true, true, false, false, false);

            verify(blobManagerJson, never()).uploadFileAndWaitForCompletion(mergedExtractFile, WAITING_TIME_MS , SLEEPING_TIME_MS);

            verify(statusHelper).setExtractionStatusIgnoreError(FAILED);
        }
    }

    private void defaultSetupForSuccessfulExecution() throws IOException {
        when(chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn(chunkRequests);
        when(chunkedProcessingConfig.getQueryThreadNo()).thenReturn(2);
        when(chunkedProcessingConfig.getEstimatedTimeToCreateInSec()).thenReturn(1);
        when(chunker.getChunkExtractFilesInOrder(any(ConcurrentHashMap.class))).thenReturn(chunkExtractFilesInOrder);
        when(dataExtractUtils.mergeJsonArrayChunkFiles(chunkExtractFilesInOrder)).thenReturn(mergedExtractFile);
        when(dataExtractUtils.compress(mergedExtractFile)).thenReturn(zippedExtractFile);
        when(chunkedProcessingConfig.isDeleteTempFiles()).thenReturn(true);
    }

    private void assertSuccessForDefaultSetup() throws IOException, InterruptedException {
        assertSuccessFor(true, true, true, true, true);
    }

    private void assertSuccessFor(boolean forChunkExtractor, boolean forChunker, boolean forBlobManager, boolean forStatusHelper, boolean forExtractUtility) throws IOException, InterruptedException {
        InOrder inOrder = inOrder(chunkExtractor, chunker, blobManagerJson, statusHelper, dataExtractUtils);

        if (forChunkExtractor) {
            inOrder.verify(chunkExtractor, times(1)).extractChunkRetryIfFails(eq(chunkRequest1), any(ConcurrentHashMap.class), eq(SALESORG_VALUE), eq(PRICELIST_VALUE), eq(yesterday), eq(stores));
            //Chunks order cannot be easily verified because of parallel execution
            verify(chunkExtractor, times(1)).extractChunkRetryIfFails(eq(chunkRequest2), any(ConcurrentHashMap.class), eq(SALESORG_VALUE), eq(PRICELIST_VALUE), eq(yesterday), eq(stores));
            verify(chunkExtractor, times(1)).extractChunkRetryIfFails(eq(chunkRequest3), any(ConcurrentHashMap.class), eq(SALESORG_VALUE), eq(PRICELIST_VALUE), eq(yesterday), eq(stores));
        }

        if (forChunker) {
            inOrder.verify(chunker).verifyAllChunksSucceeded(eq(chunkRequests), any(ConcurrentHashMap.class));
        }

        if (forBlobManager) {
            inOrder.verify(blobManagerJson).uploadFileAndWaitForCompletion(mergedExtractFile, WAITING_TIME_MS, SLEEPING_TIME_MS);
        }

        if (forStatusHelper) {
            inOrder.verify(statusHelper).setExtractStatusRetryIfFails(COMPLETED);
        }

        if (forExtractUtility) {
            ArgumentCaptor<Collection> argument = ArgumentCaptor.forClass(Collection.class);
            inOrder.verify(dataExtractUtils).deleteFilesIgnoreError(argument.capture());
            // will also delete zipped file now
            Assert.assertEquals(chunkExtractFilesInOrder.size() + 2, argument.getValue().size());
        }
    }
}