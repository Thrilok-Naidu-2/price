package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i0165" })
@DisplayName("I 0165 Multicurrency Price Acceptance Test")
public class I0165MulticurrencyPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_MULTIPLE_PRICES_STORE = "store-price-multiple-currencies.xml";

    private static final String FILENAME_PRICES_STORE_TPR = "store-price-tpr.xml";

    @Test
    @DisplayName("Should Save Store Price Message With Multiple Currencies")
    public void shouldSaveStorePriceMessageWithMultipleCurrencies() throws Exception {
        addMessageFromFile(i0165Topics.get(0), FILENAME_PRICES_MULTIPLE_PRICES_STORE);
        processMessages();
        expect(StorePriceFactory.buildMulticurrencyPrice());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Store Price Message With Tpr Fields")
    public void shouldSaveStorePriceMessageWithTprFields() throws Exception {
        addMessageFromFile(i0165Topics.get(0), FILENAME_PRICES_STORE_TPR);
        processMessages();
        expect(StorePriceFactory.buildTprPrice());
        assertActualIsExpected();
    }
}
