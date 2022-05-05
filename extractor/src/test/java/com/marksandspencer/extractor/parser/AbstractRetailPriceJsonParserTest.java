package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I2789Message;
import org.mockito.InjectMocks;

public abstract class AbstractRetailPriceJsonParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private RetailPriceJsonParser parser;

    private I2789Message message;

    private String topic;

    private long offset;

    protected void usingMessage(final I2789Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = parser.parse(message, topic, offset);
    }

}
