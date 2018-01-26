package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.PriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import com.marksandspencer.dataextract.testdata.TestData;
import com.marksandspencer.dataextract.testdata.TestDataFactory;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.IOException;
import java.util.List;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractorAsyncTest {

    private static final String JSON_FILE_PATH = "jsonFilePath";

    @Mock
    private PriceRepository repository;

    //@Mock
    //private MongoRepository<TestData, String> repository;

    @Mock
    private BlobManager blobManager;

    @Mock
    private ExtractUtility extractUtility;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @InjectMocks
    private DataExtractorAsync asyncExtractor;

    @Mock
    private List<Price> testDataList;

    private List<Price> priceDataList = PriceFactory.buildPriceDataAsList();

    @Test
    public void startDataExtract() throws IOException {
        when(repository.findAll()).thenReturn(testDataList);
        when(extractUtility.createJsonFile(testDataList)).thenReturn(JSON_FILE_PATH);

        asyncExtractor.startFullDataExtractAsync();

        InOrder inOrder = inOrder(blobManager, statusHelper);

        inOrder.verify(blobManager, times(1)).uploadFile(JSON_FILE_PATH);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

    @Test
    public void startDataExtractForSalesOrgAndPriceList() throws IOException {
        when(repository.findBySalesOrgAndPriceListForDate(anyString(), anyString(), any())).thenReturn(priceDataList);
        when(extractUtility.createJsonFile(priceDataList)).thenReturn(JSON_FILE_PATH);


        asyncExtractor.startDataExtractForSalesOrgAndPriceListAsync("6000", "22");

        InOrder inOrder = inOrder(blobManager, statusHelper);

        inOrder.verify(blobManager, times(1)).uploadFile(JSON_FILE_PATH);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingData() throws IOException {
        when(repository.findAll()).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            asyncExtractor.startFullDataExtractAsync();
            Assert.fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(blobManager, never()).uploadFile(anyString());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

}