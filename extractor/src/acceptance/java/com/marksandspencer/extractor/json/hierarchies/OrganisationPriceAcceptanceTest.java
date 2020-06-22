package com.marksandspencer.extractor.json.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("Organisation Price Acceptance Test")
public class OrganisationPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_ORGANISATION = BASE_DIRECTORY + "/sample-price-organisation.json";

    @Test
    @DisplayName("Should Save Price _ Organisation")
    public void shouldSavePrice_Organisation() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_ORGANISATION);
        processMessages();
        expect(OrganisationPriceFactory.buildPrice());
        assertActualIsExpected();
    }
}
