package com.marksandspencer.extractor.json;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;

import static org.mockito.Mockito.when;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("Filtered Price List Acceptance Test")
public class FilteredPriceListAcceptanceTest extends AbstractPriceAcceptanceTest {

    @MockBean
    private MessageFilteringConfig messageFilteringConfiguration;

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_FILTERED_PRICE_LIST = BASE_DIRECTORY + "/filters/filtered-price-list.json";

    private static final String FILENAME_PRICES_UNFILTERED_PRICE_LIST = BASE_DIRECTORY + "/filters/unfiltered-price-list.json";

    private static final String EXCLUDED_PRICE_LIST = PriceValues.EXCLUDED_PRICE_LIST;

    @Test
    @DisplayName("Should Not Process Filtered Price List Message")
    public void shouldNotProcessFilteredPriceListMessage() throws Exception {
        mockMessageFilteringConfiguration();
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_FILTERED_PRICE_LIST);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_UNFILTERED_PRICE_LIST);
        processMessages();
        expect(OrganisationPriceFactory.buildPrice());
        assertActualIsExpected();
    }

    private void mockMessageFilteringConfiguration() {
        when(messageFilteringConfiguration.getExcludedPriceLists()).thenReturn(Arrays.asList(EXCLUDED_PRICE_LIST));
    }
}
