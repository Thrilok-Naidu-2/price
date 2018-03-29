package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.factory.messages.assembler.store.I0165MessageAssembly;
import org.junit.Test;
import org.mockito.InjectMocks;

public class StorePriceExtractorTest extends AbstractPriceExtractorTest {

    @InjectMocks
    private StorePriceExtractor storePriceExtractor;

    private final I0165MessageAssembly i0165MessageAssembly = new I0165MessageAssembly();

    private I0165Message message;

    @Test
    public void shouldReturnPriceForStoreMessage() {
        usingMessage(i0165MessageAssembly.assembleData(messageTypes));

        expect(PriceFactory.getStorePrice());

        parseMessage();

        assertActualIsAsExpected();
    }

    protected void usingMessage(final I0165Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = storePriceExtractor.parse(message);
    }

}
