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

import static org.mockito.Mockito.when;

//TODO write tests
@RunWith(MockitoJUnitRunner.class)
public class PriceProcessorHelperTest {

	@Mock
	private CacheLoader cacheLoader;

	@InjectMocks
	private PriceProcessorHelper priceProcessorHelper;

	private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

	private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();


	@Test
	public void getStoresForPriceList() {
		//TODO this test is not implemented jsut moved the bits that can be reused from another test.

		when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
		when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

	}

}