package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RetailPriceParserTest extends AbstractRetailPriceParserTest {

	private I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

	@Test
	public void shouldReturnPriceForOrganisationMessage() throws Exception {
		usingMessage(i0020MessageAssembly.assembleOrganisationData());

		expect(OrganisationPriceFactory.buildPriceWithoutMergedPriceInfo());

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPricesForPriceListMessageWithFullPriceAndMarkdownPrice() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithFullPriceAndMarkdown());

		expect(PriceListPriceFactory.buildPriceWithTprWithoutMergedPriceInfo());

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceForPriceListMessageWithFullPrice() throws Exception {
		usingMessage(i0020MessageAssembly.assemblePriceListData());

		expect(PriceListPriceFactory.buildPriceWithoutMergedPriceInfo());

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceForOrganisationMessageWithMultipleCurrencies() throws Exception {
		usingMessage(i0020MessageAssembly.assembleOrganisationDataWithMultipleCurrencies());

		expect(OrganisationPriceFactory.buildMulticurrencyPriceWithoutMergedPriceInfo());

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnAssortmentTypeList() throws Exception {
		usingMessage(i0020MessageAssembly.priceDataWithAssortmentTypeList());
		parseMessage();
		assertEquals(actual.get(0).getAssortmentListType(), PriceEnums.AssortmentListType.CLOTHING_AND_HOME);

	}

}
