package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.testdata.CacheLoaderFactory;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("Price Processor Helper Test")
public class PriceProcessorHelperTest {

    @Mock
    private CacheLoader cacheLoader;

    @InjectMocks
    private PriceProcessorHelper priceProcessorHelper;

    private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

    private static final String PRICELIST = "21";

    private static final String pricelistandstoreId = "'5012068055262','5012068000781','21'";

    @Test
    @DisplayName("Get Stores For Price List")
    public void getStoresForPriceList() {
        when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
        assertNotNull(priceProcessorHelper.getStoresForPriceList(PRICELIST));
    }

    @Test
    @DisplayName("Get Stores For Price List And Price List")
    public void getStoresForPriceListAndPriceList() {
        when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
        assertThat(priceProcessorHelper.getStoresForPriceListAndPriceList(PRICELIST), is(pricelistandstoreId));

    }
}
