package com.marksandspencer.extractor.json;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
		"kafka.listeningInterface=i2789"
})
@Ignore
public class MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

	private static final String BASE_DIRECTORY = "json";

	private static final String FILENAME_PRICES_PRICELIST_DIRC = BASE_DIRECTORY  +  "/sample-price-pricelist-dirc.json";

	private static final String FILENAME_PRICES_DIRC_ORG = BASE_DIRECTORY + "/sample-price-dirc-org.json";

	private static final String FILENAME_PRICES_MODI_ORG = BASE_DIRECTORY + "/sample-price-modi-org.json";

	private static final String FILENAME_PRICES_MODI_ORG2 = BASE_DIRECTORY + "/sample-price-modi-org2.json";

	private static final String FILENAME_PRICES_DIRC_ORG2 = BASE_DIRECTORY + "/sample-price-dirc-org1.json";


	@Test
	public void shouldSaveDircMessage() throws Exception {
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST_DIRC);
		processMessages();

		expect(PriceListPriceFactory.buildPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircAndModiPrice() throws Exception {
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DIRC_ORG);
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MODI_ORG);
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MODI_ORG2);

		processMessages();
		expect(PriceFactory.getPriceWithDircAndModi());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveModiAndDircPrice() throws Exception {
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MODI_ORG2);
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DIRC_ORG2);
		processMessages();
		expect(PriceFactory.getPriceWithModiAndDirc());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircModiAndDircPrice() throws Exception {
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DIRC_ORG);
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MODI_ORG);
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_MODI_ORG2);
		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DIRC_ORG2);
		processMessages();
		expect(PriceFactory.getPriceWithDircModiAndDirc());
		assertActualIsExpected();
	}

//tODO
//	@Test
//
//	public void shouldIgnoreEmptyPriceAndSaveNextPrice() throws Exception {
//		addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY);
//		processMessages();
//
//		expect(OrganisationPriceFactory.buildPrice());
//
//		assertActualIsExpected();
//	}






}
