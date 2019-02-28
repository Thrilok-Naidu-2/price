package com.marksandspencer.extractor.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
        "kafka.listeningInterface=i0165",
                                })
public class StorePriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_STORE = "sample-price-store.xml";

    @Test
    public void shouldSavePrice_Store() throws Exception {
        addMessageFromFile(i0165Topics.get(0), FILENAME_PRICES_STORE);
        processMessages();

        expect(StorePriceFactory.buildPrice());

        assertActualIsExpected();
    }

}
