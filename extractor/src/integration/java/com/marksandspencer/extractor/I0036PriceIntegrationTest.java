package com.marksandspencer.extractor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i0036" })
@DisplayName("I 0036 Price Integration Test")
public class I0036PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private final String priceListPriceMessage = "sample-price-pricelist.xml";

    private final String organisationPriceMessage = "sample-price-organisation.xml";

    @Test
    @DisplayName("Should Save Price List Price")
    public void shouldSavePriceListPrice() throws Exception {
        addMessageFromFile(priceListPriceMessage);
        processMessage(i0036Topics.get(0));
        assertResponseForPriceListPrice();
    }

    @Test
    @DisplayName("Should Save Orgranisation Price")
    public void shouldSaveOrgranisationPrice() throws Exception {
        addMessageFromFile(organisationPriceMessage);
        processMessage(i0036Topics.get(0));
        assertResponseForOrganisationPrice();
    }
}
