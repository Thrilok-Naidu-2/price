package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.testdata.CacheLoaderFactory;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;
import static org.hamcrest.CoreMatchers.is;

@RunWith(MockitoJUnitRunner.class)
public class PriceProcessorHelperTest {

	@Mock
	private CacheLoader cacheLoader;

	@InjectMocks
	private PriceProcessorHelper priceProcessorHelper;

	private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

	private static final String PRICELIST = "21";

	private static final String pricelistandstoreId = "'5012068055262','5012068000781','21'";

	@Test
	public void getStoresForPriceList() {
		when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
		assertNotNull(priceProcessorHelper.getStoresForPriceList(PRICELIST));
	}

	@Test
	public void getStoresForPriceListAndPriceList() {
		when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);

		assertThat(priceProcessorHelper.getStoresForPriceListAndPriceList(PRICELIST), is(pricelistandstoreId));
	}
}