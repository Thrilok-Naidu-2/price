package com.marksandspencer.extractor;

import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
        "kafka.listeningInterface=i0036"
                                })
public class I0036PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private final String priceListPriceMessage = "sample-price-pricelist.xml";

    private final String organisationPriceMessage = "sample-price-organisation.xml";

    @Test
    public void shouldSavePriceListPrice() throws Exception {
        addMessageFromFile(priceListPriceMessage);
        processMessage(i0036Topics.get(0));
        assertResponseForPriceListPrice();
    }

    @Test
    public void shouldSaveOrgranisationPrice() throws Exception {
        addMessageFromFile(organisationPriceMessage);
        processMessage(i0036Topics.get(0));
        assertResponseForOrganisationPrice();
    }

}
