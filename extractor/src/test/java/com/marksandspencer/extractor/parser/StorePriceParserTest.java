package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.factory.messages.assembler.store.I0165MessageAssembly;
import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

@DisplayName("Store Price Parser Test")
public class StorePriceParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private StorePriceParser parser;

    private final I0165MessageAssembly i0165MessageAssembly = new I0165MessageAssembly();

    private I0165Message message;

    @Test
    @DisplayName("Should Return Price For Store Message")
    public void shouldReturnPriceForStoreMessage() {
        usingMessage(i0165MessageAssembly.assembleData());
        expect(StorePriceFactory.buildPriceWithoutMergedPriceInfo());
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Average Price For Store Message")
    public void shouldReturnAveragePriceForStoreMessage() {
        usingMessage(i0165MessageAssembly.assembleDataForAverageAmount());
        expect(StorePriceFactory.buildPriceWithAverageAmount());
        parseMessage();
        assertActualIsAsExpected();
    }

    protected void usingMessage(final I0165Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = parser.parse(message);
    }
}
