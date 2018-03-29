package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import org.junit.Test;

public class PriceExtractorTest extends AbstractRetailPriceExtractorTest {

//	@InjectMocks
//	private StorePriceExtractor storePriceExtractor;

//	private I0165MessageAssembly i0165MessageAssembly;

	private I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

	@Test
	public void shouldReturnPriceForOrganisationMessage() throws Exception {
		usingMessage(i0020MessageAssembly.assembleOrganisationData(messageTypes));

		expect(PriceFactory.getPriceWithMainChainSite());

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPricesForPriceListMessageWithFullPriceAndMarkdownPrice() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithFullPriceAndMarkdown(messageTypes));

		expect(PriceFactory.getPriceWithFullAndMarkdown());

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceForPriceListMessageWithFullPrice() throws Exception {
		usingMessage(i0020MessageAssembly.assemblePriceListData(messageTypes));

		expect(PriceFactory.getOutletPrice());

		parseMessage();
		assertActualIsAsExpected();
	}

/*	@Test
	public void shouldReturnStorePrice() throws Exception {
		validateShouldReturnStorePrice();
	}*/

	@Test
	public void shouldReturnPriceForMainchainMessageWithMultipleCurrencies() throws Exception {
		usingMessage(i0020MessageAssembly.assembleOrganisationDataWithMultipleCurrencies(messageTypes));

		expect(PriceFactory.getPriceWithMainChainAndMultipleCurrencies());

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
