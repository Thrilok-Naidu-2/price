package com.marksandspencer.extractor.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=true"})
public class OutOfSequenceMulticurrencyPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE = "sample-price-pricelist-multiple-currencies-different-date-range.xml";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES = "sample-price-pricelist-mixed-up-currencies.xml";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL = "sample-price-pricelist-mixed-up-currencies-initial.xml";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP = "sample-price-pricelist-mixed-up-currencies-initial-gbp.xml";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED = "sample-price-pricelist-mixed-up-currencies-updated.xml";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0 = "sample-price-pricelist-mixed-up-currencies-vka0.xml";

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED = "sample-price-pricelist-multiple-currencies-different-date-range-updated.xml";

    private static final String FILENAME_PRICES_SINGLE_CURRENCY_GBP = "sample-price-mainchain-single-currency_gbp.xml";

    private static final String FILENAME_PRICES_SINGLE_CURRENCY_EUR = "sample-price-mainchain-single-currency_eur.xml";



    @Test
    public void shouldSaveMessageWithMixedUpCurrencies() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);

        processMessages();

        expect(OrganisationPriceFactory.buildMixedCurrencies());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageWithMixedUpCurrenciesWithExistingPriceInGbp() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
        processMessages();

        expect(OutOfSequencePriceFactory.buildUpdatedMixedCurrenciesWithExistingPriceInGbp());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageWithMixedUpCurrenciesWithVka0() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0);

        processMessages();

        expect(OutOfSequencePriceFactory.buildMixedCurrenciesWithVka0());

        assertActualIsExpected();
    }



    @Test
    public void shouldSaveMessagesWhenCurrencyTypeIsDifferentThanExisting() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);

        processMessages();

        expect(OutOfSequencePriceFactory.buildPriceWithDifferentCurrencyTypeThanExisting());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessagesWithSingleCurrencyAndExistingMultipleCurrencies() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);

        processMessages();

        expect(OrganisationPriceFactory.buildPriceWithMultipleCurrencyAndSingleExistingCurrency());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMultipleCurrenciesMessageAndSingleCurrencyExistingPrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);

        processMessages();

        expect(OrganisationPriceFactory.buildPriceWithSingleCurrencyAndMultipleExistingCurrencies());

        assertActualIsExpected();
    }



}
