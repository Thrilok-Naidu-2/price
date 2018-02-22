package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.PriceRepository;
import com.marksandspencer.dataextract.testdata.CacheLoaderFactory;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import org.junit.Assert;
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
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyObject;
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

    @Mock
    private BlobManager blobManager;

    @Mock
    private ExtractUtility extractUtility;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @InjectMocks
    private DataExtractorAsync asyncExtractor;

    @Mock
    private CacheLoader cacheLoader;

    private List<RetailPrice> retailPriceDataList = PriceFactory.buildRetailPriceDataAsList();

    private List<Price> wholesalePriceDataList = PriceFactory.buildWholesalePriceDataAsList()

    private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

    private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();

    @Test
    public void startDataExtractForRetailPriceSalesOrgAndPriceList() throws IOException {
        when(repository.findRetailPriceBySalesOrgAndPriceListForDate(anyString(), anyString(), any(), anyList())).thenReturn(retailPriceDataList);
        when(extractUtility.createJsonFile(priceDataList)).thenReturn(JSON_FILE_PATH);
        when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

        asyncExtractor.startDataExtractForSalesOrgAndPriceListAsync("6000", "21", "Retail");

        InOrder inOrder = inOrder(blobManager, statusHelper);

        inOrder.verify(blobManager, times(1)).uploadFile(JSON_FILE_PATH);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingRetailPriceData() throws IOException {
        when(repository.findBySalesOrgAndPriceListForDate(anyString(), anyString(), anyObject(), anyList())).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            asyncExtractor.startDataExtractForSalesOrgAndPriceListAsync("6000", "22");
            Assert.fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(blobManager, never()).uploadFile(anyString());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

}