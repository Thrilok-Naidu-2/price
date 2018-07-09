package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String FILENAME_PRICES_PRICELIST_DIRC = "sample-price-pricelist-dirc.xml";

	private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_PRICELIST_WHOLESALE = "sample-price-pricelist-wholesale.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

	private static final String FILENAME_WHOLESALE_PRICE_MULTIPLE_ARTICLES = "sample-wholesale-price-with-multiple-articles.xml";

	private static final String FILENAME_WHOLESALE_LATEST_PRICE_MULTIPLE_ARTICLES = "sample-wholesale-latest-price-with-multiple-articles.xml";

	private static final String FILENAME_WHOLESALE_PRICE_MULTIPLE_NODES = "sample-price-wholesale-multiple-nodes.xml";

	private static final String FILENAME_LATEST_WHOLESALE_PRICE_MULTIPLE_NODES = "sample-price-latest-wholesale-multiple-nodes.xml";

	private static final String FILENAME_WHOLESALE_WITH_VKA0 = "sample-price-wholesale-with-vka0.xml";


	@Test
	public void shouldSaveDircMessage() throws Exception {
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_PRICELIST_DIRC);
		processMessages();

		expect(PriceListPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircAndModiPrice() throws Exception {
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_DIRC_PRICELIST);
		forMessageType(PriceEnums.AssortmentListIndicator.MODI);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MODI_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MODI_PRICELIST2);


		//addMessageFromFile(i0020Topic, FILENAME_PRICES_MODI_PRICELIST2);

		processMessages();
		expect(PriceFactory.getPriceWithDircAndModi());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveModiAndDircPrice() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MODI_PRICELIST2);
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_DIRC_PRICELIST2);
		processMessages();
		expect(PriceFactory.getPriceWithModiAndDirc());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircModiAndDircPrice() throws Exception {
		addMessageFromFile(i0020Topic, FILENAME_PRICES_DIRC_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MODI_PRICELIST);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_MODI_PRICELIST2);
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(i0020Topic, FILENAME_PRICES_DIRC_PRICELIST2);
		processMessages();
		expect(PriceFactory.getPriceWithDircModiAndDirc());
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

	@Test
	public void shouldNotUpdateLastUpdatedAndMessageIdForArticlesNotInNewMessage() throws Exception {

		addMessageFromFile(i0036Topic, FILENAME_WHOLESALE_PRICE_MULTIPLE_ARTICLES);

		addMessageFromFile(i0036Topic, FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

		expect(PriceListPriceFactory.buildWholesalePrice());

		assertActualIsExpected();

		expect(PriceListPriceFactory.buildWholesalePriceWithMultipleArticles());

		assertActualIsExpected(PriceValues.ARTICLE_NUMBER_WHOLESALE);
	}

	@Test
	public void shouldUpdateLastUpdatedAndMessageIdForArticlesOnlyInNewMessage() throws Exception {

		addMessageFromFile(i0036Topic, FILENAME_PRICES_PRICELIST_WHOLESALE);

		addMessageFromFile(i0036Topic, FILENAME_WHOLESALE_LATEST_PRICE_MULTIPLE_ARTICLES);

		processMessages();

		expect(PriceListPriceFactory.buildLatestWholesalePrice());

		assertActualIsExpected();

		expect(PriceListPriceFactory.buildLatestWholesalePriceWithMultipleArticles());

		assertActualIsExpected(PriceValues.ARTICLE_NUMBER_WHOLESALE);
	}

	@Test
	public void shouldNotUpdateLastUpdatedAndMessageIdForNodesNotInNewMessage() throws Exception {

		addMessageFromFile(i0036Topic, FILENAME_WHOLESALE_PRICE_MULTIPLE_NODES);

		addMessageFromFile(i0036Topic, FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

    	expect(PriceListPriceFactory.buildWholesalePriceWithMultipleNodes());

		assertActualIsExpected();

	}

	@Test
	public void shoulUpdateLastUpdatedAndMessageIdForNodesOnlyInNewMessage() throws Exception {

		addMessageFromFile(i0036Topic, FILENAME_PRICES_PRICELIST_WHOLESALE);

		addMessageFromFile(i0036Topic, FILENAME_LATEST_WHOLESALE_PRICE_MULTIPLE_NODES);

		processMessages();

		expect(PriceListPriceFactory.buildLatestWholesalePriceWithMultipleNodes());

		assertActualIsExpected();

	}

	@Test
	public void shouldNotUpdateLastUpdatedAndMessageIdWhenNoVka0InNewMessage() throws Exception {

		addMessageFromFile(i0036Topic, FILENAME_WHOLESALE_WITH_VKA0);

		addMessageFromFile(i0036Topic, FILENAME_PRICES_PRICELIST_WHOLESALE);

		processMessages();

		expect(PriceListPriceFactory.buildWholesalePriceWithVka0());

		assertActualIsExpected();

	}

}
