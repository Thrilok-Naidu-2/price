package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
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
import static com.marksandspencer.dataextract.configuration.Constant.RETAIL;
import static com.marksandspencer.dataextract.configuration.Constant.WHOLESALE;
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
    private RetailPriceRepository retailPriceRepository;

    @Mock
    private WholesalePriceRepository wholesalePriceRepository;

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

    private List<Price> wholesalePriceDataList = PriceFactory.buildWholesalePriceDataAsList();

    private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

    private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();

    private static final String SALESORG = "6000";

    private static final String PRICELIST = "21";

    private static final String TEST_EXCEPTION = "Test exception";

    private static final String SHOULD_RECIVE_EXCEPTION = "Should receive exception.";

    @Test
    public void startDataExtractForRetailPriceSalesOrgAndPriceList() throws IOException {
        when(retailPriceRepository.findRetailPriceBySalesOrgAndPriceListForDate(anyString(), anyString(), anyObject(), anyList())).thenReturn(retailPriceDataList);
        when(extractUtility.createJsonFile(retailPriceDataList)).thenReturn(JSON_FILE_PATH);
        when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

        asyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG, PRICELIST, RETAIL);

        InOrder inOrder = inOrder(blobManager, statusHelper);

        inOrder.verify(blobManager, times(1)).uploadFile(JSON_FILE_PATH);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingRetailPriceData() throws IOException {
        when(retailPriceRepository.findRetailPriceBySalesOrgAndPriceListForDate(anyString(), anyString(), anyObject(), anyList())).thenThrow(new IllegalArgumentException(TEST_EXCEPTION));

        try {
            asyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG, PRICELIST, RETAIL);
            Assert.fail(SHOULD_RECIVE_EXCEPTION);
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(blobManager, never()).uploadFile(anyString());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

    @Test
    public void startDataExtractForWholesalePriceSalesOrgAndPriceList() throws IOException {
        when(wholesalePriceRepository.findWholesalePriceBySalesOrgAndPriceListForDate(anyString(), anyString(), anyObject(), anyList())).thenReturn(wholesalePriceDataList);
        when(extractUtility.createJsonFile(wholesalePriceDataList)).thenReturn(JSON_FILE_PATH);
        when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

        asyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG, PRICELIST, WHOLESALE);

        InOrder inOrder = inOrder(blobManager, statusHelper);

        inOrder.verify(blobManager, times(1)).uploadFile(JSON_FILE_PATH);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingWholesalePriceData() throws IOException {
        when(wholesalePriceRepository.findWholesalePriceBySalesOrgAndPriceListForDate(anyString(), anyString(), anyObject(), anyList())).thenThrow(new IllegalArgumentException(TEST_EXCEPTION));

        try {
            asyncExtractor.startDataExtractForSalesOrgAndPriceListAsync(SALESORG, PRICELIST, WHOLESALE);
            Assert.fail(SHOULD_RECIVE_EXCEPTION);
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(blobManager, never()).uploadFile(anyString());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }
}