package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import org.mockito.InjectMocks;

public abstract class AbstractRetailPriceParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private RetailPriceParser parser;

    private I0020Message message;

    private PriceReconciliationData priceReconciliationData = new PriceReconciliationData();

    protected void usingMessage(final I0020Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = parser.parse(message, priceReconciliationData, null, 0);
    }

}
