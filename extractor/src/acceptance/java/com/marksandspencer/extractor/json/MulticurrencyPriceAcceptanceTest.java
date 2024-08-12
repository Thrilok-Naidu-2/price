package com.marksandspencer.extractor.json;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@Disabled
@TestPropertySource(properties = {
        "spring.kafka.listeningInterface=i2789"
        })
public class MulticurrencyPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_MULTIPLE_PRICES = BASE_DIRECTORY + "/sample-price-mainchain-multiple-currencies.json";

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE = BASE_DIRECTORY + "/sample-price-pricelist-multiple-currencies-different-date-range.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES = BASE_DIRECTORY +  "/sample-price-pricelist-mixed-up-currencies.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies-initial.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies-initial-gbp.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED = BASE_DIRECTORY  + "/sample-price-pricelist-mixed-up-currencies-updated.json";

    private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0 = BASE_DIRECTORY + "/sample-price-pricelist-mixed-up-currencies-vka0.json";

    private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED =  BASE_DIRECTORY + "/sample-price-pricelist-multiple-currencies-different-date-range-updated.json";

    private static final String FILENAME_PRICES_SINGLE_CURRENCY_GBP = BASE_DIRECTORY + "/sample-price-mainchain-single-currency-gbp.json";

    private static final String FILENAME_PRICES_SINGLE_CURRENCY_EUR = BASE_DIRECTORY + "/sample-price-mainchain-single-currency-eur.json";


    @Test
    public void testMessagesWithMainchainAndMultipleCurrencies() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTIPLE_PRICES);
        processMessages();

        expect(OrganisationPriceFactory.buildMulticurrencyPrice());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageWithMultipleCurrenciesAndDifferentDateRanges() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
        processMessages();

        expect(OrganisationPriceFactory.buildMulticurrencyPriceWithDifferentDateRanges());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageWithMixedUpCurrencies() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        processMessages();

        expect(OrganisationPriceFactory.buildMixedCurrencies());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageWithMixedUpCurrenciesWhenNoExistingPriceExists() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        processMessages();

        expect(OrganisationPriceFactory.buildMixedCurrencies());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageWithMixedUpCurrenciesWithExistingPriceInGbp() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
        processMessages();

        expect(OrganisationPriceFactory.buildMixedCurrenciesWithExistingPriceInGbp());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessageUpdatedWithMixedUpCurrenciesWithExistingPriceInGbp() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
        processMessages();

        expect(OrganisationPriceFactory.buildUpdatedMixedCurrenciesWithExistingPriceInGbp());

        assertActualIsExpected();
    }


    @Test
    public void shouldSaveMessageWithMixedUpCurrenciesWithVka0() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0);

        processMessages();

        expect(OrganisationPriceFactory.buildMixedCurrenciesWithVka0());

        assertActualIsExpected();
    }


    @Test
    public void shouldSaveMessagesWhenCurrencyTypeIsDifferentThanExisting() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);

        processMessages();

        expect(OrganisationPriceFactory.buildPriceWithDifferentCurrencyTypeThanExisting());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMessagesWithMultipleCurrencyAndSingleExistingCurrency() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED);

        processMessages();

        expect(OrganisationPriceFactory.buildPriceWithMultipleCurrencyAndSingleExistingCurrency());

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveSingleCurrencyMessagesAndMultipleCurrencyExistingPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);

        processMessages();

        expect(OrganisationPriceFactory.buildPriceWithSingleCurrencyAndMultipleExistingCurrencies());

        assertActualIsExpected();
    }

    @Test
    public void shouldUpdatePriceWithMultipleCurrenciesAndDifferentDateRanges() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED);

        processMessages();

        expect(OrganisationPriceFactory.buildUpdatedMulticurrencyPriceWithDifferentDateRanges());

        assertActualIsExpected();
    }


}
