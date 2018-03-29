package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import org.junit.Test;


public class PriceExtractorTest extends AbstractPriceExtractorTest {

//	@InjectMocks
//	private StorePriceExtractor storePriceExtractor;

//	private I0165MessageAssembly i0165MessageAssembly;

	private static final Price PRICE_FULL = PriceFactory.getPriceWithMainChainSite();

	private static final Price PRICE_FULL_AND_MARKDOWN = PriceFactory.getPriceWithFullAndMarkdown();

	private static final Price PRICE_OUTLET = PriceFactory.getOutletPrice();

	private static final Price PRICE_MULTIPLE_CURRENCIES = PriceFactory.getPriceWithMainChainAndMultipleCurrencies();

	@Test
	public void shouldReturnPriceForMainchainMessage() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForMainChain(messageTypes));

		expect(PRICE_FULL);

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPricesForPriceListMessageWithFullPriceAndMarkdownPrice() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForPriceMarkDown(messageTypes));

		expect(PRICE_FULL_AND_MARKDOWN);

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceForPriceListMessageWithFullPrice() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForOutlet(messageTypes));

		expect(PRICE_OUTLET);

		parseMessage();
		assertActualIsAsExpected();
	}

/*	@Test
	public void shouldReturnStorePrice() throws Exception {
		validateShouldReturnStorePrice();
	}*/

	@Test
	public void shouldReturnPriceForMainchainMessageWithMultipleCurrencies() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForMainChainWithMultipleCurrencies(messageTypes));

		expect(PRICE_MULTIPLE_CURRENCIES);

		parseMessage();
		assertActualIsAsExpected();
	}

//	private  void validateShouldReturnStorePrice() throws Exception {
//		final I0165Message i0165Message = i0165MessageAssembly.assembleData(messageTypes);
//		final List<Price> priceList = storePriceExtractor.parse(i0165Message);
//		assertResponseForStorePrice(priceList);
//	}

//	private void assertResponseForStorePrice(final List<Price> priceList) {
//		assertPriceResponse(priceList, STORE_SITENO);
//	}

}
