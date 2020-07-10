package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.CacheLoaderFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public abstract class AbstractPriceParserTest {

    @Mock
    private M032Service m032Service;

    @Mock
    private M031Service m031Service;

    @Mock
    private CacheLoader cacheLoader;

    private Price expected;

    protected List<Price> actual;

    protected static List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache;


    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        setupM032Service();
        setupM031Service();
		glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();
		setupCacheLoader();

    }

    private void setupM032Service() throws Exception {
        when(m032Service.contains(PriceValues.NODE_ID_PRICE_LIST)).thenReturn(false);
        when(m032Service.contains(PriceValues.NODE_ID_ORGANISATION)).thenReturn(true);
    }

    private void setupM031Service() throws Exception {
        when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_PRICE_LIST)).thenReturn(PriceValues.NODE_ID_PRICE_LIST);
        when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_ORGANISATION)).thenReturn(PriceValues.NODE_ID_ORGANISATION);
    }

    private void setupCacheLoader() throws Exception {
        when(cacheLoader.getProductCatchweightCacheList()).thenReturn(CacheLoaderFactory.getProductCatchweight());
		when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

	}

    protected void expect(final Price expected) {
        this.expected = expected;
    }

    protected void assertActualIsAsExpected() {
        assertThat(actual.size(), is(1));
        assertThat(actual.get(0), is(expected));
    }

}
