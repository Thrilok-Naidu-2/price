package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
        "spring.kafka.listeningInterface=i0165"
        })
public class I0165MulticurrencyPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_MULTIPLE_PRICES_STORE = "store-price-multiple-currencies.xml";

    private static final String FILENAME_PRICES_STORE_TPR = "store-price-tpr.xml";

    @Test
    public void shouldSaveStorePriceMessageWithMultipleCurrencies() throws Exception {
        addMessageFromFile(i0165Topics.get(0), FILENAME_PRICES_MULTIPLE_PRICES_STORE);
        processMessages();

        expect(StorePriceFactory.buildMulticurrencyPrice());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveStorePriceMessageWithTprFields() throws Exception {
        addMessageFromFile(i0165Topics.get(0), FILENAME_PRICES_STORE_TPR);
        processMessages();

        expect(StorePriceFactory.buildTprPrice());

        assertActualIsExpected();
    }
}
