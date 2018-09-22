package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.Test;

public class MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String FILENAME_PRICES_PRICELIST_DIRC = "sample-price-pricelist-dirc.xml";

	private static final String FILENAME_PRICES_PRICELIST_DIRC_OOS1 = "testingoos1.xml";

	private static final String FILENAME_PRICES_PRICELIST_DIRC_OOS2 = "testingoos2.xml";

	private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_PRICELIST_WHOLESALE = "sample-price-pricelist-wholesale.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

	private static final String FILENAME_PRICE_MULTIPLE_ARTICLES = "sample-price-with-multiple-articles.xml";

	private static final String FILENAME_LATEST_PRICE_MULTIPLE_ARTICLES = "sample-latest-price-with-multiple-articles.xml";

	private static final String FILENAME_PRICE_DIFFERENT_NODE = "sample-price-different-node.xml";

	private static final String FILENAME_LATEST_PRICE_DIFFERENT_NODE = "sample-latest-price-different-node.xml";

	private static final String FILENAME_PRICE_WITH_VKA0 = "sample-price-with-vka0.xml";

	private static final String FILENAME_PRICE_WITH_SAME_PRICES_AS_EXISTING = "sample-price-pricelist-prices-same-as-existing.xml";



	@Test
	public void shouldSaveDircMessage() throws Exception {
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST_DIRC);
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
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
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
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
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

	@Test
	public void shouldSaveWholesalePrice() throws Exception {
		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

		expect(PriceListPriceFactory.buildWholesalePrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldNotUpdateReconciliationDataForArticlesNotInNewMessage() throws Exception {

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_MULTIPLE_ARTICLES);

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

		expect(PriceListPriceFactory.buildWholesalePrice());

		assertActualIsExpected();

		expect(PriceListPriceFactory.buildWholesalePriceWithMultipleArticles());

		assertActualIsExpected(PriceValues.ARTICLE_NUMBER_WHOLESALE);
	}

	@Test
	public void shouldUpdateReconciliationDataForArticlesOnlyInNewMessage() throws Exception {

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);

		addMessageFromFile(i0036Topics.get(0), FILENAME_LATEST_PRICE_MULTIPLE_ARTICLES);

		processMessages();

		expect(PriceListPriceFactory.buildLatestWholesalePrice());

		assertActualIsExpected();

		expect(PriceListPriceFactory.buildLatestWholesalePriceWithMultipleArticles());

		assertActualIsExpected(PriceValues.ARTICLE_NUMBER_WHOLESALE);
	}

	@Test
	public void shouldNotUpdateReconciliationDataForNodesNotInNewMessage() throws Exception {

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_DIFFERENT_NODE);

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

		expect(PriceListPriceFactory.buildWholesalePriceWithMultipleNodes());

		assertActualIsExpected();

	}

	@Test
	public void shouldUpdateReconciliationDataForNodesOnlyInNewMessage() throws Exception {

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);

		addMessageFromFile(i0036Topics.get(0), FILENAME_LATEST_PRICE_DIFFERENT_NODE);

		processMessages();

		expect(PriceListPriceFactory.buildLatestWholesalePriceWithMultipleNodes());

		assertActualIsExpected();

	}

	@Test
	public void shouldNotUpdateReconciliationDataWhenNoVka0InNewMessage() throws Exception {

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_WITH_VKA0);

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

		expect(PriceListPriceFactory.buildWholesalePriceWithVka0());

		assertActualIsExpected();

	}

	@Test
	public void shouldUpdateReconciliationDataWhenSamePricesInNewMessage() throws Exception {

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);

		addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_WITH_SAME_PRICES_AS_EXISTING);

		processMessages();

		expect(PriceListPriceFactory.buildPriceSameAsExisting());

		assertActualIsExpected();

	}


}
