package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.Test;
//import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
//import java.util.List;

import static org.mockito.Mockito.when;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class FilteredPriceListAcceptanceTest extends AbstractPriceAcceptanceTest {

    @MockBean
    private MessageFilteringConfig messageFilteringConfiguration;

    private static final String FILENAME_PRICES_FILTERED_PRICE_LIST = "filters/filtered-price-list.xml";

    private static final String FILENAME_PRICES_UNFILTERED_PRICE_LIST = "filters/unfiltered-price-list.xml";

    private static final String UNFILTERED_PRICE_LIST = PriceValues.SITE_REFERENCE_ORGANISATION;

    private final String i0020Topic = i0020Topics.get(0);

    @Test
    public void shouldNotProcessFilteredPriceListMessage() throws Exception {
        mockMessageFilteringConfiguration();
        addMessageFromFile(i0020Topic, FILENAME_PRICES_FILTERED_PRICE_LIST);
        addMessageFromFile(i0020Topic, FILENAME_PRICES_UNFILTERED_PRICE_LIST);
        processMessages();

        expect(OrganisationPriceFactory.buildPrice());

        assertActualIsExpected();
    }

    private void mockMessageFilteringConfiguration() {
        String filteredTopic = i0020Topic;
        when(messageFilteringConfiguration.getAllowedPriceLists()).thenReturn(Arrays.asList(UNFILTERED_PRICE_LIST));
        when(messageFilteringConfiguration.getFilteredTopics()).thenReturn(Arrays.asList(filteredTopic));
    }

}
