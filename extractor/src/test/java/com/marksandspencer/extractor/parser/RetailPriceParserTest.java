package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.Test;

public class RetailPriceParserTest extends AbstractRetailPriceParserTest {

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

		expect(PriceListPriceFactory.buildPrice());

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceForMainchainMessageWithMultipleCurrencies() throws Exception {
		usingMessage(i0020MessageAssembly.assembleOrganisationDataWithMultipleCurrencies(messageTypes));

		expect(PriceFactory.getPriceWithMainChainAndMultipleCurrencies());

		parseMessage();
		assertActualIsAsExpected();
	}

}
