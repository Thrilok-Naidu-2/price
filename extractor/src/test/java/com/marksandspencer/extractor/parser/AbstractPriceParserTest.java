package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.CacheLoaderFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(Parameterized.class)
public abstract class AbstractPriceParserTest {

    @Mock
    private M032Service m032Service;

    @Mock
    private M031Service m031Service;

    @Mock
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

    private Price expected;

    protected List<PriceEnums.AssortmentListIndicator> messageTypes = new ArrayList<>();

    protected List<Price> actual;

    @Parameterized.Parameter
    public PriceEnums.AssortmentListIndicator messageType;

    @Parameterized.Parameters(name = "{index}: assortmentListIndicator: {0}")
    public static Object[] data() {
        return new Object[]{
                PriceEnums.AssortmentListIndicator.DIRC,
                PriceEnums.AssortmentListIndicator.INIT,
                PriceEnums.AssortmentListIndicator.MODI,
        };
    }

    protected static List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache;


    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        setupM032Service();
        setupM031Service();

        forMessageType(messageType);
        when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(messageTypes);
        glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();

    }

    private void setupM032Service() throws Exception {
        when(m032Service.contains(PriceValues.NODE_ID_PRICE_LIST)).thenReturn(false);
        when(m032Service.contains(PriceValues.NODE_ID_ORGANISATION)).thenReturn(true);
    }

    private void setupM031Service() throws Exception {
        when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_PRICE_LIST)).thenReturn(PriceValues.NODE_ID_PRICE_LIST);
        when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_ORGANISATION)).thenReturn(PriceValues.NODE_ID_ORGANISATION);
    }

    private void forMessageType(final PriceEnums.AssortmentListIndicator type) {
        messageTypes.add(type);
    }

    protected void expect(final Price expected) {
        this.expected = expected;
    }

    protected void assertActualIsAsExpected() {
        assertThat(actual.size(), is(1));
        assertThat(actual.get(0), is(expected));
    }

}
