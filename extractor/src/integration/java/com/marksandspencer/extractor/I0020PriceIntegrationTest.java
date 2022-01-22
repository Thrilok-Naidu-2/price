package com.marksandspencer.extractor;

import org.junit.jupiter.api.Test;

public class I0020PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private final String priceListPriceMessage = "sample-price-pricelist.xml";

    private final String organisationPriceMessage = "sample-price-organisation.xml";

    private final String messageWithDeactivatedTpr = "sample-price-org-deactivated-tpr.xml";


    @Test
    public void shouldSavePriceListPrice() throws Exception {
        addMessageFromFile(priceListPriceMessage);
        processMessage(i0020Topics.get(0));
        assertResponseForPriceListPrice();
    }

    @Test
    public void shouldSaveOrganisationPrice() throws Exception {
        addMessageFromFile(organisationPriceMessage);
        processMessage(i0020Topics.get(0));
        assertResponseForOrganisationPrice();
    }

    @Test
    public void shouldSavePriceWithDeactivatedTprs() throws Exception {
        addMessageFromFile(messageWithDeactivatedTpr);
        processMessage(i0020Topics.get(0));
        assertResponseForOrgPriceWithDeactivatedTpr();
    }

}
