package com.marksandspencer.extractor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i0165" })
@DisplayName("I 0165 Price Integration Test")
public class I0165PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private final String storePriceMessage = "sample-price-store.xml";

    @Test
    @DisplayName("Should Save Store Price Message")
    public void shouldSaveStorePriceMessage() throws Exception {
        addMessageFromFile(storePriceMessage);
        processMessage(i0165Topics.get(0));
        assertResponseForStorePrice();
    }
}
