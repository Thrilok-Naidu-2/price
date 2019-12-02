package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.Test;

public class MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String FILENAME_PRICES_PRICELIST_DIRC = "sample-price-pricelist-dirc.xml";

	private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

	private static final String FILENAME_PRICES_JSON1 = "sample-price-json1.json";

	@Test
	public void shouldSaveDircMessage() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST_DIRC);
		processMessages();

		expect(PriceListPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveJsonMessage() throws Exception {
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_JSON1);
		processMessages();

		expect(PriceListPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircAndModiPrice() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);

		processMessages();
		expect(PriceFactory.getPriceWithDircAndModi());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveModiAndDircPrice() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST2);
		processMessages();
		expect(PriceFactory.getPriceWithModiAndDirc());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircModiAndDircPrice() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST2);
		processMessages();
		expect(PriceFactory.getPriceWithDircModiAndDirc());
		assertActualIsExpected();
	}


	@Test
	public void shouldIgnoreEmptyPriceAndSaveNextPrice() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY);
		processMessages();

		expect(OrganisationPriceFactory.buildPrice());

		assertActualIsExpected();
	}
}
