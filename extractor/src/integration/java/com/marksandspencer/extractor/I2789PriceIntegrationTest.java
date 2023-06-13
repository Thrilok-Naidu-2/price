package com.marksandspencer.extractor;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@Disabled
@TestPropertySource(properties = {
        "spring.kafka.listeningInterface=i2789"
        })

public class I2789PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private static final String BASE_DIRECTORY = "json";


    private final String priceListPriceMessage = BASE_DIRECTORY + "/sample-price-pricelist.json";

    private final String organisationPriceMessage = BASE_DIRECTORY + "/sample-price-organisation.json";

    @Test
    public void shouldSavePriceListPrice() throws Exception {
        addMessageFromFile(priceListPriceMessage);
        processMessage(i2789Topics.get(0));
        assertResponseForPriceListPrice();
    }

    @Test
    public void shouldSaveOrganisationPrice() throws Exception {
        addMessageFromFile(organisationPriceMessage);
        processMessage(i2789Topics.get(0));
        assertResponseForOrganisationPrice();
    }

}
