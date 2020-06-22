package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;

@DisplayName("Abstract Retail Price Parser Test")
public abstract class AbstractRetailPriceParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private RetailPriceParser parser;

    private I0020Message message;

    protected void usingMessage(final I0020Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = parser.parse(message);
    }
}
