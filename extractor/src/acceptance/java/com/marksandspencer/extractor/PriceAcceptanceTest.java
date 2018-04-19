package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class PriceAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String FILENAME_PRICES_PRICELIST = "sample-price-pricelist.xml";

	private static final String FILENAME_PRICES_PRICELIST_VALID_FROM_DATE_BEFORE_MESSAGE_TIMESTAMP = "sample-price-pricelist-valid-from-date-before-message-timestamp.xml";

	private static final String FILENAME_PRICES_PRICELIST_ALTERNATIVE_PRICE = "sample-price-pricelist-alternative-price.xml";

	private static final String FILENAME_PRICES_PRICELIST_OOS = "sample-price-pricelist-outofseq.xml";

	private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

	private static final String FILENAME_PRICES_PRICELIST_FUTURE_RECORDS = "sample-price-pricelist-future-records.xml";

	private static final String FILENAME_PRICES_PRICELIST_TPR = "sample-price-pricelist-TPR.xml";

	private static final String FILENAME_PRICES_ORGANISATION_OLD = "sample-price-organisation-old.xml";

	private static final String FILENAME_PRICES_DIRC = "sample-price-dirc.xml";

	private static final String FILENAME_PRICES_STORE = "sample-price-store.xml";

	private static final String FILENAME_PRICES_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_WHOLESALE = "sample-price-wholesale.xml";

	@Test
	public void shouldSavePrice_PriceListOrganisation() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_ORGANISATION);

		processMessages();

		expect(PriceFactory.getPriceListAndOrganisationPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrices_PriceListOldOrganisation() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_ORGANISATION_OLD);
		processMessages();

		expect(PriceFactory.getPriceListAndOutOfSequenceOrganisationPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_Store() throws Exception {
		addMessageFromFile(i0165Topic, FILENAME_PRICES_STORE);
		processMessages();

		expect(PriceFactory.getStorePrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_PriceListStore() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0165Topic, FILENAME_PRICES_STORE);

		processMessages();

		expect(PriceFactory.getStorePriceAndPriceList());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircMessage() throws Exception {
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_DIRC);
		processMessages();

		expect(PriceFactory.getPriceWithDirc());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_Organisation() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_ORGANISATION);
		processMessages();

		expect(PriceFactory.getOrganisationPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldIgnoreEmptyPriceAndSaveNextPrice() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_EMPTY);
		processMessages();

		expect(PriceFactory.getPriceWithMainChainSite());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveWholesalePrice() throws Exception {
		addMessageFromFile(i0036Topic, FILENAME_PRICES_WHOLESALE);

		processMessages();

		expect(PriceFactory.getWholesalePriceListPrice());

		assertActualIsExpected();
	}

}
