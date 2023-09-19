package com.marksandspencer.extractor;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
        "spring.kafka.listeningInterface=i0165"
        })
public class I0165PriceIntegrationTest extends AbstractPriceIntegrationTest {

    private final String storePriceMessage = "sample-price-store.xml";

    private final String storePriceMessageWithDeactivatedTpr = "sample-price-store-deactivated-tpr.xml";


    @Test
    public void shouldSaveStorePriceMessage() throws Exception {
        addMessageFromFile(storePriceMessage);
        processMessage(i0165Topics.get(0));
        assertResponseForStorePrice();
    }

    @Test
    public void shouldSaveStorePriceWithDeactivatedTprMessage() throws Exception {
        addMessageFromFile(storePriceMessageWithDeactivatedTpr);
        processMessage(i0165Topics.get(0));
        assertResponseForStorePriceWithDeactivatedTpr();
    }
}
