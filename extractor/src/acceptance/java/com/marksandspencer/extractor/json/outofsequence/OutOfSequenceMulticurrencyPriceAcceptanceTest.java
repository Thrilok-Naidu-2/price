package com.marksandspencer.extractor.json.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "shouldProcessOutOfSequencePrices=true", "kafka.listeningInterface=i2789" })
@DisplayName("Out Of Sequence Multicurrency Price Acceptance Test")
public class OutOfSequenceMulticurrencyPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE = BASE_DIRECTORY + "/sample-price-pricelist-multiple-currencies-different-date-range.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies-initial.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies-initial-gbp.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies-updated.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0 = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies-vka0.json";

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED = BASE_DIRECTORY + "/sample-price-pricelist-multiple-currencies-different-date-range-updated.json";

    private static final String FILENAME_PRICES_SINGLE_CURRENCY_GBP = BASE_DIRECTORY + "/sample-price-mainchain-single-currency-gbp.json";

    private static final String FILENAME_PRICES_SINGLE_CURRENCY_EUR = BASE_DIRECTORY + "/sample-price-mainchain-single-currency-eur.json";

    @Test
    @DisplayName("Should Save Message With Mixed Up Currencies")
    public void shouldSaveMessageWithMixedUpCurrencies() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
        processMessages();
        expect(OrganisationPriceFactory.buildMixedCurrencies());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Message With Mixed Up Currencies With Existing Price In Gbp")
    public void shouldSaveMessageWithMixedUpCurrenciesWithExistingPriceInGbp() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
        processMessages();
        expect(OutOfSequencePriceFactory.buildUpdatedMixedCurrenciesWithExistingPriceInGbp());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Message With Mixed Up Currencies With Vka 0")
    public void shouldSaveMessageWithMixedUpCurrenciesWithVka0() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0);
        processMessages();
        expect(OutOfSequencePriceFactory.buildMixedCurrenciesWithVka0());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Messages When Currency Type Is Different Than Existing")
    public void shouldSaveMessagesWhenCurrencyTypeIsDifferentThanExisting() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);
        processMessages();
        expect(OutOfSequencePriceFactory.buildPriceWithDifferentCurrencyTypeThanExisting());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Messages With Single Currency And Existing Multiple Currencies")
    public void shouldSaveMessagesWithSingleCurrencyAndExistingMultipleCurrencies() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);
        processMessages();
        expect(OrganisationPriceFactory.buildPriceWithMultipleCurrencyAndSingleExistingCurrency());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Multiple Currencies Message And Single Currency Existing Price")
    public void shouldSaveMultipleCurrenciesMessageAndSingleCurrencyExistingPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
        processMessages();
        expect(OrganisationPriceFactory.buildPriceWithSingleCurrencyAndMultipleExistingCurrencies());
        assertActualIsExpected();
    }
}
