package com.marksandspencer.extractor.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class OrganisationPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

    private final String i0020Topic = i0020Topics.get(0);

    @Test
    public void shouldSavePrice_Organisation() throws Exception {
        addMessageFromFile(i0020Topic, FILENAME_PRICES_ORGANISATION);
        processMessages();

        expect(OrganisationPriceFactory.buildPrice());

        assertActualIsExpected();
    }

}
