package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I2789Message;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;

@DisplayName("Abstract Retail Price Json Parser Test")
public abstract class AbstractRetailPriceJsonParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private RetailPriceJsonParser parser;

    private I2789Message message;

    protected void usingMessage(final I2789Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = parser.parse(message);
    }
}
