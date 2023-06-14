package com.marksandspencer.extractor;

//import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
//import org.junit.jupiter.api.Test;

public class MulticurrencyPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

//	private static final String FILENAME_PRICES_MULTIPLE_PRICES = "sample-price-mainchain-multiple-currencies.xml";
//
//	private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE = "sample-price-pricelist-multiple-currencies-different-date-range.xml";
//
//	private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES = "sample-price-pricelist-mixed-up-currencies.xml";
//
//	private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL = "sample-price-pricelist-mixed-up-currencies-initial.xml";
//
//	private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP = "sample-price-pricelist-mixed-up-currencies-initial-gbp.xml";
//
//	private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED = "sample-price-pricelist-mixed-up-currencies-updated.xml";
//
//	private static final String FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0 = "sample-price-pricelist-mixed-up-currencies-vka0.xml";
//
//	private static final String FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED = "sample-price-pricelist-multiple-currencies-different-date-range-updated.xml";
//
//	private static final String FILENAME_PRICES_SINGLE_CURRENCY_GBP = "sample-price-mainchain-single-currency_gbp.xml";
//
//	private static final String FILENAME_PRICES_SINGLE_CURRENCY_EUR = "sample-price-mainchain-single-currency_eur.xml";
//
//
//	@Test
//	public void testMessagesWithMainchainAndMultipleCurrencies() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTIPLE_PRICES);
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildMulticurrencyPrice());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldSaveMessageWithMultipleCurrenciesAndDifferentDateRanges() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildMulticurrencyPriceWithDifferentDateRanges());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldSaveMessageWithMixedUpCurrencies() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildMixedCurrencies());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldSaveMessageWithMixedUpCurrenciesWhenNoExistingPriceExists() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildMixedCurrencies());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldSaveMessageWithMixedUpCurrenciesWithExistingPriceInGbp() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildMixedCurrenciesWithExistingPriceInGbp());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldSaveMessageUpdatedWithMixedUpCurrenciesWithExistingPriceInGbp() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL_GBP);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_UPDATED);
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildUpdatedMixedCurrenciesWithExistingPriceInGbp());
//
//		assertActualIsExpected();
//	}
//
//
//	@Test
//	public void shouldSaveMessageWithMixedUpCurrenciesWithVka0() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_INITIAL);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MIXED_UP_CURRENCIES_VKA0);
//
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildMixedCurrenciesWithVka0());
//
//		assertActualIsExpected();
//	}
//
//
//	@Test
//	public void shouldSaveMessagesWhenCurrencyTypeIsDifferentThanExisting() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);
//
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildPriceWithDifferentCurrencyTypeThanExisting());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldSaveMessagesWithMultipleCurrencyAndSingleExistingCurrency() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_GBP);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED);
//
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildPriceWithMultipleCurrencyAndSingleExistingCurrency());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldSaveSingleCurrencyMessagesAndMultipleCurrencyExistingPrice() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_CURRENCY_EUR);
//
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildPriceWithSingleCurrencyAndMultipleExistingCurrencies());
//
//		assertActualIsExpected();
//	}
//
//	@Test
//	public void shouldUpdatePriceWithMultipleCurrenciesAndDifferentDateRanges() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTICURRENCY_DIFFERENT_DATE_RANGE_UPDATED);
//
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildUpdatedMulticurrencyPriceWithDifferentDateRanges());
//
//		assertActualIsExpected();
//	}

	//	@Test
//	public void shouldSavePrice_Multicurrency_DifferentDateRanges() throws Exception {
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST);
//		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST_MULTICURRENCY_DIFFERENT_DATE_RANGE);
//
//		processMessages();
//
//		expect(PriceFactory.getPriceWithMultipleCurrenciesInDifferentDateRange());
//
//		assertActualIsExpected();
//	}

}
