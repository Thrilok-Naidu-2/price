package com.marksandspencer.extractor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("I 2789 Price Integration Test")
public class I2789PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private static final String BASE_DIRECTORY = "json";

    private final String priceListPriceMessage = BASE_DIRECTORY + "/sample-price-pricelist.json";

    private final String organisationPriceMessage = BASE_DIRECTORY + "/sample-price-organisation.json";

    @Test
    @DisplayName("Should Save Price List Price")
    public void shouldSavePriceListPrice() throws Exception {
        addMessageFromFile(priceListPriceMessage);
        processMessage(i2789Topics.get(0));
        assertResponseForPriceListPrice();
    }

    @Test
    @DisplayName("Should Save Organisation Price")
    public void shouldSaveOrganisationPrice() throws Exception {
        addMessageFromFile(organisationPriceMessage);
        processMessage(i2789Topics.get(0));
        assertResponseForOrganisationPrice();
    }
}
