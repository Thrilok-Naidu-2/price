package com.marksandspencer.extractor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("I 0020 Price Integration Test")
public class I0020PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private final String priceListPriceMessage = "sample-price-pricelist.xml";

    private final String organisationPriceMessage = "sample-price-organisation.xml";

    @Test
    @DisplayName("Should Save Price List Price")
    public void shouldSavePriceListPrice() throws Exception {
        addMessageFromFile(priceListPriceMessage);
        processMessage(i0020Topics.get(0));
        assertResponseForPriceListPrice();
    }

    @Test
    @DisplayName("Should Save Organisation Price")
    public void shouldSaveOrganisationPrice() throws Exception {
        addMessageFromFile(organisationPriceMessage);
        processMessage(i0020Topics.get(0));
        assertResponseForOrganisationPrice();
    }
}
