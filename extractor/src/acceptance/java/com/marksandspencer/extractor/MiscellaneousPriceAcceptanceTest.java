package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String FILENAME_PRICES_PRICELIST_DIRC = "sample-price-pricelist-dirc.xml";

	private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_PRICELIST_WHOLESALE = "sample-price-pricelist-wholesale.xml";

	@Test
	public void shouldSaveDircMessage() throws Exception {
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_DIRC);
		processMessages();

		expect(PriceListPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldIgnoreEmptyPriceAndSaveNextPrice() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_ORGANISATION_EMPTY);
		processMessages();

		expect(OrganisationPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveWholesalePrice() throws Exception {
		addMessageFromFile(i0036Topic, FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

		expect(PriceListPriceFactory.buildWholesalePrice());

		assertActualIsExpected();
	}

}
