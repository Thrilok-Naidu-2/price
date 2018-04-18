package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceFactory;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class PriceAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String FILENAME_PRICES_PRICELIST = "sample-price-pricelist.xml";

	private static final String FILENAME_PRICES_PRICELIST_OOS = "sample-price-pricelist-outofseq.xml";

	private static final String FILENAME_PRICES_PRICELIST_OLD = "sample-price-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_MULTIPLE_UOM = "sample-price-pricelist-multiple-uom.xml";

	private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES = "sample-price-mainchain-multiple-currencies.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE = "sample-price-pricelist-multiple-currencies_samedaterange.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE1 = "sample-price-pricelist-multiple-currencies_samedaterange1.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE2 = "sample-price-pricelist-multiple-currencies_samedaterange2.xml";

	private static final String FILENAME_PRICES_PRICELIST_MULTICURRENCY_DIFFERENT_DATE_RANGE = "sample-price-pricelist-multiple-currencies-different-date-range.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_STORE = "store-price-multiple-currencies.xml";

	private static final String FILENAME_PRICES_PRICELIST_FUTURE_RECORDS = "sample-price-pricelist-future-records.xml";

	private static final String FILENAME_PRICES_PRICELIST_TPR = "sample-price-pricelist-TPR.xml";

	private static final String FILENAME_PRICES_ORGANISATION_OLD = "sample-price-organisation-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_PAST_CURRENT_FUTURE = "sample-price-pricelist-current-future.xml";

	private static final String FILENAME_PRICES_DIRC = "sample-price-dirc.xml";

	private static final String FILENAME_PRICES_STORE = "sample-price-store.xml";

	private static final String FILENAME_PRICES_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_KGM_UOM = "sample-price-kgm-uom.xml";

	private static final String FILENAME_PRICES_EA_UOM = "sample-price-ea-uom.xml";

	private static final String FILENAME_PRICES_KGM_UOM_CW_UNIT_TYPE_CODE = "sample-price-kgm-uom-cw-unit-type-code.xml";

	private static final String FILENAME_PRICES_EA_UOM_CW_UNIT_TYPE_CODE = "sample-price-ea-uom-cw-unit-type-code.xml";

	private static final String FILENAME_PRICES_EA_UOM_SL_UNIT_TYPE_CODE = "sample-price-ea-uom-sl-unit-type-code.xml";

	private static final String FILENAME_PRICES_KGM_EA_UOM = "sample-price-ea-and-kgm-uom-cw-unit-type.xml";

	private static final String FILENAME_PRICES_WHOLESALE = "sample-price-wholesale.xml";

	@Value("${kafka.topic.i0020}")
	private String i0020Topic;

	@Value("${kafka.topic.i0165}")
	private String i0165Topic;

	@Value("${kafka.topic.i0036}")
	private String i0036Topic;

	@Test
	public void shouldSavePrice_PriceList() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		processMessages();

		expect(PriceFactory.getPriceListPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_PriceListOrganisation() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_ORGANISATION);

		processMessages();

		expect(PriceFactory.getPriceListAndOrganisationPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldNotSaveOutofSequencePrice() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_OOS);
		processMessages();

		expect(PriceFactory.getPriceListPrice());

		assertActualIsExpected();
	}

	@Test
	public void testMessagesWithMainchainAndMultipleCurrencies() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MULTIPLE_PRICES);
		processMessages();

		expect(PriceFactory.getPriceWithMainChainAndMultipleCurrencies());

		assertActualIsExpected();
	}

	@Test
	public void testMessagesWithMultipleCurrenciesInSameDateRange() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE1);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE2);
		processMessages();

		expect(PriceFactory.getPriceWithMultipleCurrenciesInSameDateRange());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_PriceList_PastAndFuture() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_MULTIPLE_UOM);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_FUTURE_RECORDS);
		processMessages();

		expect(PriceFactory.getPriceWithPriceListHierarchyTypeAndPastAndFutureDates());

		assertActualIsExpected();
	}

	@Test
	public void shouldNotSavePrice_OutOfSequence() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_OLD);
		processMessages();

		expect(PriceFactory.getPriceListPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldNotSavePrice_Duplicate() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		processMessages();

		expect(PriceFactory.getPriceListPrice());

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
	public void shouldSavePrices_PriceListTpr() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_TPR);
		processMessages();

		expect(PriceFactory.getPriceListPriceWithTpr());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrices_PriceList_UpdatePriceStartDateWithCurrentTimestamp() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_PAST_CURRENT_FUTURE);
		processMessages();

		expect(PriceFactory.getPriceListPriceWithCurrentAndFutureDatedRecords());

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
		addMessageFromFile(i0020Topic, FILENAME_PRICES_STORE);
		addMessageFromFile(i0165Topic, FILENAME_PRICES_PRICELIST);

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
	public void shouldSaveStorePriceMessageWithMultipleCurrencies() throws Exception {
		addMessageFromFile(i0165Topic, FILENAME_PRICES_MULTIPLE_PRICES_STORE);
		processMessages();

		expect(PriceFactory.getStorePriceWithMultipleCurrencies());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_Organisation() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_ORGANISATION);
		processMessages();

		expect(PriceFactory.getOrganisationPrice());

		assertActualIsExpected();
	}

//	@Test
//	public void shouldSavePrice_Multicurrency_DifferentDateRanges() throws Exception {
//		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST);
//		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_MULTICURRENCY_DIFFERENT_DATE_RANGE);
//
//		processMessages();
//
//		expect(PriceFactory.getPriceWithMultipleCurrenciesInDifferentDateRange());
//
//		assertActualIsExpected();
//	}

	@Test
	public void shouldIgnoreEmptyPriceAndSaveNextPrice() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_EMPTY);
		processMessages();

		expect(PriceFactory.getPriceWithMainChainSite());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePriceWithKgmUom() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_KGM_UOM);

		processMessages();

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true));

		assertActualIsExpected();

	}

	@Test
	public void shouldSavePriceWithEaUom() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_EA_UOM);

		processMessages();

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true));

		assertActualIsExpected();

	}

	@Test
	public void shouldSavePriceWithKgmAndEaUom() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_KGM_EA_UOM);

		processMessages();

		expect(PriceFactory.getPriceWithEaAndKgmUoms());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveKgmPriceAsActiveWithUnitTypeCodeCw() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_KGM_UOM_CW_UNIT_TYPE_CODE);

		processMessages();

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true));

		assertActualIsExpected();

	}

	@Test
	public void shouldSaveEaPriceAsInactiveWithUnitTypeCodeCw() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_EA_UOM_CW_UNIT_TYPE_CODE);

		processMessages();

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, false));

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePriceWithBaseUomWithUnitTypeCodeSl() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_EA_UOM_SL_UNIT_TYPE_CODE);

		processMessages();

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true));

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
