package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.factory.messages.assembler.store.I0165MessageAssembly;
import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import org.junit.Test;
import org.mockito.InjectMocks;



public class StorePriceParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private StorePriceParser parser;

    private final I0165MessageAssembly i0165MessageAssembly = new I0165MessageAssembly();

    private I0165Message message;

    private PriceReconciliationData priceReconciliationData = new PriceReconciliationData();


    @Test
    public void shouldReturnPriceForStoreMessage() {

        usingMessage(i0165MessageAssembly.assembleData());

        expect(StorePriceFactory.buildPriceWithoutMergedPriceInfo());

        parseMessage();

        assertActualIsAsExpected();
    }


	@Test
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
        actual = parser.parse(message, priceReconciliationData, null, 0);
    }

}
