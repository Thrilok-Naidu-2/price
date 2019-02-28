package com.marksandspencer.extractor;

import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
        "kafka.listeningInterface=i0165"
                                })
public class I0165PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private final String storePriceMessage = "sample-price-store.xml";

    @Test
    public void shouldSaveStorePriceMessage() throws Exception {
        addMessageFromFile(storePriceMessage);
        processMessage(i0165Topics.get(0));
        assertResponseForStorePrice();
    }
}
