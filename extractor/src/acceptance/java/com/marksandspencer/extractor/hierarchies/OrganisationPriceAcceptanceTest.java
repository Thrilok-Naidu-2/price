package com.marksandspencer.extractor.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Organisation Price Acceptance Test")
public class OrganisationPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

    @Test
    @DisplayName("Should Save Price _ Organisation")
    public void shouldSavePrice_Organisation() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION);
        processMessages();
        expect(OrganisationPriceFactory.buildPrice());
        assertActualIsExpected();
    }
}
