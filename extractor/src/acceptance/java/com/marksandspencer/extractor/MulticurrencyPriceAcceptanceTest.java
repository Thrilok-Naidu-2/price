package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import org.junit.Test;

public class MulticurrencyPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_MULTIPLE_PRICES = "sample-price-mainchain-multiple-currencies.xml";

    private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE = "sample-price-pricelist-multiple-currencies_samedaterange.xml";

    private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE1 = "sample-price-pricelist-multiple-currencies_samedaterange1.xml";

    private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE2 = "sample-price-pricelist-multiple-currencies_samedaterange2.xml";

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE = "sample-price-pricelist-multiple-currencies-different-date-range.xml";

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED = "sample-price-pricelist-multiple-currencies-different-date-range-updated.xml";

    private static final String FILENAME_PRICES_MULTIPLE_PRICES_STORE = "store-price-multiple-currencies.xml";


    @Test
    public void testMessagesWithMainchainAndMultipleCurrencies() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_MULTIPLE_PRICES);
        processMessages();

        expect(OrganisationPriceFactory.buildMulticurrencyPrice());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageWithMultipleCurrenciesAndDifferentDateRanges() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
        processMessages();

        expect(OrganisationPriceFactory.buildMulticurrencyPriceWithDifferentDateRanges());

        assertActualIsExpected();
    }

    @Test
    public void shouldUpdatePriceWithMultipleCurrenciesAndDifferentDateRanges() throws Exception {
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED);

        processMessages();

        expect(OrganisationPriceFactory.buildUpdatedMulticurrencyPriceWithDifferentDateRanges());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveStorePriceMessageWithMultipleCurrencies() throws Exception {
        addMessageFromFile(i0165Interface.get(0), FILENAME_PRICES_MULTIPLE_PRICES_STORE);
        processMessages();

        expect(StorePriceFactory.buildMulticurrencyPrice());

        assertActualIsExpected();
    }

    //	@Test
//	public void shouldSavePrice_Multicurrency_DifferentDateRanges() throws Exception {
//		addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST);
//		addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_PRICELIST_MULTICURRENCY_DIFFERENT_DATE_RANGE);
//
//		processMessages();
//
//		expect(PriceFactory.getPriceWithMultipleCurrenciesInDifferentDateRange());
//
//		assertActualIsExpected();
//	}

}
