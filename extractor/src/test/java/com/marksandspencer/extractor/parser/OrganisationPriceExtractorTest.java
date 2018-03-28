package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.messages.retail.I0020MessageAssembly;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

public class OrganisationPriceExtractorTest {

    @Mock
    private M031Service m031Service;

    @Mock
    private M032Service m032Service;

    @Mock
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

    @InjectMocks
    private PriceExtractor priceExtractor;

    private final I0020MessageAssembly messageAssembler = new I0020MessageAssembly();

    private static final String SITE_NO = "Z200";

    private static final String NODE_ID = "1000";

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void shouldParseOrganisationPrice() throws Exception {
        when(m031Service.getPriceListFromSiteRef(SITE_NO)).thenReturn(NODE_ID);
        when(m032Service.contains(NODE_ID)).thenReturn(true);

        final List<String> messageTypes = new ArrayList<>();
        messageTypes.add(Constant.MODI);

        final I0020Message message = messageAssembler.assembleDataForMainChain(messageTypes);
        final List<Price> priceList = priceExtractor.parse(message);
        assertThat(priceList.get(0).getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.ORGANISATION));
    }

}
