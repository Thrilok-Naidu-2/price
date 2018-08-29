package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.testdata.CacheLoaderFactory;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.isNotNull;
import static org.mockito.Mockito.when;
import static org.hamcrest.CoreMatchers.is;

@RunWith(MockitoJUnitRunner.class)
public class PriceProcessorHelperTest {

	@Mock
	private CacheLoader cacheLoader;

	@InjectMocks
	private PriceProcessorHelper priceProcessorHelper;

	private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

	private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();

	private static final String PRICELIST = "21";

	private static final String pricelistandstoreId = "'5526','0078','21'";

	@Test
	public void getStoresForPriceList() {
		when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
		when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

		assertNotNull(priceProcessorHelper.getStoresForPriceList(PRICELIST));
	}

	@Test
	public void getStoresForPriceListAndPriceList() {
		when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
		when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

		assertThat(priceProcessorHelper.getStoresForPriceListAndPriceList(PRICELIST), is(pricelistandstoreId));
	}
}