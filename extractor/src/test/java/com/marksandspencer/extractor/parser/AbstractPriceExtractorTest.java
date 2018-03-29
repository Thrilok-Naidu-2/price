package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.retail.I0020MessageAssembly;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(Parameterized.class)
public abstract class AbstractPriceExtractorTest {

    @Mock
    private M032Service m032Service;

    @Mock
    private M031Service m031Service;

    @Mock
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

    @InjectMocks
    private PriceExtractor priceExtractor;

    private Price expected;

    private I0020Message message;

    protected List<String> messageTypes = new ArrayList<>();

    private List<Price> actual;

    protected I0020MessageAssembly i0020MessageAssembly;

    @Parameterized.Parameter
    public String messageType;

    @Parameterized.Parameters(name = "{index}: assortmentListIndicator: {0}")
    public static Object[] data() {
        return new Object[]{
                Constant.MODI,
                Constant.DIRC,
                Constant.INIT
        };
    }

    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        setupM032Service();
        setupM031Service();
        i0020MessageAssembly = new I0020MessageAssembly();
//		i0165MessageAssembly = new I0165MessageAssembly();

        forMessageType(messageType);
        when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(messageTypes);
    }

    private void setupM032Service() throws Exception {
        when(m032Service.contains(PriceValues.NODE_ID_PRICE_LIST)).thenReturn(false);
        when(m032Service.contains(PriceValues.NODE_ID_ORGANISATION)).thenReturn(true);
    }

    private void setupM031Service() throws Exception {
        when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_PRICE_LIST)).thenReturn(PriceValues.NODE_ID_PRICE_LIST);
        when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_ORGANISATION)).thenReturn(PriceValues.NODE_ID_ORGANISATION);
    }

    private void forMessageType(final String type) {
        messageTypes.add(type);
    }

    protected void usingMessage(final I0020Message message) {
        this.message = message;
    }

    protected void expect(final Price expected) {
        this.expected = expected;
    }

    protected void parseMessage() {
        actual = priceExtractor.parse(message);
    }

    protected void assertActualIsAsExpected() {
        assertThat(actual.size(), is(1));
        assertThat(actual.get(0), is(expected));
    }

}
