package com.marksandspencer.extractor.json.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("Price List Price Acceptance Test")
public class PriceListPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_PRICELIST = BASE_DIRECTORY + "/sample-price-pricelist.json";

    private static final String FILENAME_PRICES_PRICELIST_VALID_FROM_DATE_BEFORE_MESSAGE_TIMESTAMP = "sample-price-pricelist-valid-from-date-before-message-timestamp.xml";

    private static final String FILENAME_PRICES_PRICELIST_TPR = BASE_DIRECTORY + "/sample-price-pricelist-TPR.json";

    private static final String FILENAME_PRICES_PRICELIST_ALTERNATIVE_PRICE = BASE_DIRECTORY + "/sample-price-pricelist-alternative-price.json";

    private static final String FILENAME_PRICES_PRICELIST_OOS = BASE_DIRECTORY + "/sample-price-pricelist-outofseq.json";

    private static final String FILENAME_PRICES_PRICELIST_FUTURE_CLOSING_OLD_PRICE = BASE_DIRECTORY + "/sample-price-pricelist-future-closing-old-price.json";

    private static final Price FULL_PRICE = PriceListPriceFactory.buildPrice();

    @Test
    @DisplayName("Should Save Price _ Price List")
    public void shouldSavePrice_PriceList() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST);
        processMessages();
        expect(FULL_PRICE);
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Prices _ Price List Markdown")
    public void shouldSavePrices_PriceListMarkdown() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST_TPR);
        processMessages();
        expect(PriceListPriceFactory.buildPriceWithTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Not Save Outof Sequence Price")
    public void shouldNotSaveOutofSequencePrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST_OOS);
        processMessages();
        expect(FULL_PRICE);
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Not Save Price _ Duplicate Timestamp")
    public void shouldNotSavePrice_DuplicateTimestamp() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST_ALTERNATIVE_PRICE);
        processMessages();
        expect(FULL_PRICE);
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Update Price _ Price List _ Closing Old Price")
    public void shouldUpdatePrice_PriceList_ClosingOldPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST_FUTURE_CLOSING_OLD_PRICE);
        processMessages();
        expect(PriceListPriceFactory.buildPriceWithPastAndFutureDates());
        assertActualIsExpected();
    }

    @Test
    @Disabled
    @DisplayName("Should Save Prices _ Price List _ Update Price Start Date With Current Timestamp")
    public void shouldSavePrices_PriceList_UpdatePriceStartDateWithCurrentTimestamp() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST_VALID_FROM_DATE_BEFORE_MESSAGE_TIMESTAMP);
        processMessages();
        expect(FULL_PRICE);
        assertActualIsExpected();
    }
}
