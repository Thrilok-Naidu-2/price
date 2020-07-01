package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Arrays;

import static org.mockito.Mockito.when;

@DisplayName("Filtered Price List Acceptance Test")
public class FilteredPriceListAcceptanceTest extends AbstractPriceAcceptanceTest {

    @MockBean
    private MessageFilteringConfig messageFilteringConfiguration;

    private static final String FILENAME_PRICES_FILTERED_PRICE_LIST = "filters/filtered-price-list.xml";

    private static final String FILENAME_PRICES_UNFILTERED_PRICE_LIST = "filters/unfiltered-price-list.xml";

    private static final String EXCLUDED_PRICE_LIST = PriceValues.EXCLUDED_PRICE_LIST;

    @Test
    @DisplayName("Should Not Process Filtered Price List Message")
    public void shouldNotProcessFilteredPriceListMessage() throws Exception {
        mockMessageFilteringConfiguration();
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_FILTERED_PRICE_LIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_UNFILTERED_PRICE_LIST);
        processMessages();
        expect(OrganisationPriceFactory.buildPrice());
        assertActualIsExpected();
    }

    private void mockMessageFilteringConfiguration() {
        when(messageFilteringConfiguration.getExcludedPriceLists()).thenReturn(Arrays.asList(EXCLUDED_PRICE_LIST));
    }
}
