package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import org.mockito.InjectMocks;

public abstract class AbstractRetailPriceParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private RetailPriceParser parser;

    private I0020Message message;

    private String topic;

    private long offset;

    protected void usingMessage(final I0020Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = parser.parse(message, topic, offset);
    }

}
