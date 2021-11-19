package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled
public class DeactivatedTprsAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String FILENAME_PRICES_PRICELIST_DIRC = "sample-price-pricelist-dirc.xml";

	private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

	@Test
	public void shouldSaveDeactivatedTprs() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST_DIRC);
		processMessages();

		expect(PriceListPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDeactivatedTprAlongWithValidTpr() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);

		processMessages();
		expect(PriceFactory.getPriceWithDircAndModi());
		assertActualIsExpected();
	}

	@Test
	public void shouldMaintainDeactivatedTprHistory() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST2);
		processMessages();
		expect(PriceFactory.getPriceWithModiAndDirc());
		assertActualIsExpected();
	}

	@Test
	public void shouldMaintainOverlappingDeactivatedTprHistory() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST2);
		processMessages();
		expect(PriceFactory.getPriceWithDircModiAndDirc());
		assertActualIsExpected();
	}


	@Test
	public void shouldNotSaveDeactivatedTprForShortenedTpr() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY);
		processMessages();

		expect(OrganisationPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldNotSaveDuplicateDeactivatedTpr() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY);
		processMessages();

		expect(OrganisationPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldRetainHistoricalDeactivatedTpr() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY);
		processMessages();

		expect(OrganisationPriceFactory.buildPrice());

		assertActualIsExpected();
	}
}
