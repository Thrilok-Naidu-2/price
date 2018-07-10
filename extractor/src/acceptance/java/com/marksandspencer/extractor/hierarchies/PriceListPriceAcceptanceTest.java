package com.marksandspencer.extractor.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class PriceListPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_PRICELIST = "sample-price-pricelist.xml";

    private static final String FILENAME_PRICES_PRICELIST_VALID_FROM_DATE_BEFORE_MESSAGE_TIMESTAMP = "sample-price-pricelist-valid-from-date-before-message-timestamp.xml";

    private static final String FILENAME_PRICES_PRICELIST_TPR = "sample-price-pricelist-TPR.xml";

    private static final String FILENAME_PRICES_PRICELIST_ALTERNATIVE_PRICE = "sample-price-pricelist-alternative-price.xml";

    private static final String FILENAME_PRICES_PRICELIST_OOS = "sample-price-pricelist-outofseq.xml";

    private static final String FILENAME_PRICES_PRICELIST_FUTURE_RECORDS = "sample-price-pricelist-future-records.xml";

    private static final String FILENAME_PRICES_PRICELIST_FUTURE_CLOSING_OLD_PRICE = "sample-price-pricelist-future-closing-old-price.xml";

    private static final Price FULL_PRICE = PriceListPriceFactory.buildPrice();

    @Test
    public void shouldSavePrice_PriceList() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST);
        processMessages();

        expect(FULL_PRICE);

        assertActualIsExpected();
    }

    @Test
    public void shouldSavePrices_PriceListMarkdown() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST_TPR);
        processMessages();

        expect(PriceListPriceFactory.buildPriceWithMarkdown());

        assertActualIsExpected();
    }

    @Test
    public void shouldNotSaveOutofSequencePrice() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST_OOS);
        processMessages();

        expect(FULL_PRICE);

        assertActualIsExpected();
    }

    @Test
    public void shouldNotSavePrice_DuplicateTimestamp() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST_ALTERNATIVE_PRICE);
        processMessages();

        expect(FULL_PRICE);

        assertActualIsExpected();
    }

    @Test
    public void shouldUpdatePrice_PriceList_ClosingOldPrice() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST_FUTURE_CLOSING_OLD_PRICE);
        processMessages();

        expect(PriceListPriceFactory.buildPriceWithPastAndFutureDates());

        assertActualIsExpected();
    }

    @Test
    public void shouldSavePrice_PriceList_PastAndFuture() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST_FUTURE_RECORDS);
        processMessages();

        expect(PriceListPriceFactory.buildPriceWithPastAndFutureDates());

        assertActualIsExpected();
    }

    @Test
    @Ignore
    public void shouldSavePrices_PriceList_UpdatePriceStartDateWithCurrentTimestamp() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST_VALID_FROM_DATE_BEFORE_MESSAGE_TIMESTAMP);
        processMessages();

        expect(FULL_PRICE);

        assertActualIsExpected();
    }

}
