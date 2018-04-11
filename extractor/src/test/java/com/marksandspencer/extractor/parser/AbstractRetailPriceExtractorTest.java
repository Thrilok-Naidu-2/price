package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import org.mockito.InjectMocks;

public abstract class AbstractRetailPriceExtractorTest extends AbstractPriceExtractorTest {

    @InjectMocks
    private GenericPriceParser priceExtractor;

    private I0020Message message;

    protected void usingMessage(final I0020Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = priceExtractor.parse(message);
    }

}
