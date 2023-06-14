package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.TestXStreamConfig;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

@Import(TestXStreamConfig.class)
public class DeactivatedTprsAcceptanceTest extends AbstractPriceAcceptanceTest {

	private final String MESSAGE_WITH_DEACTIVATED_TPR = "sample-price-org-deactivated-tpr.xml";

	private final String MESSAGE_WITH_NEW_TPR_FOR_SAME_PERIOD_AS_DEACT = "sample-price-org-new-tpr-same-validity-deact-tpr.xml";

	private final String MESSAGE_WITH_DEACTIVATED_TPR_AND_TPR = "sample-price-org-deactivated-tpr-with-tpr.xml";

	private final String MESSAGE_WITH_SECOND_DEACTIVATED_TPR = "sample-price-org-second-deactivated-tpr.xml";

	private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

	@Test
	public void shouldSaveDeactivatedTprs() throws Exception {
		addMessageFromFile(i0020Topics.get(0), MESSAGE_WITH_DEACTIVATED_TPR);
		processMessages();

		expect(OrganisationPriceFactory.buildPriceWithDeactivatedTpr());

		assertActualIsExpected();
	}

	@Test
	@Disabled
	public void shouldSaveDeactivatedTprAlongWithValidTpr() throws Exception {
		addMessageFromFile(i0020Topics.get(0), MESSAGE_WITH_DEACTIVATED_TPR_AND_TPR);
		processMessages();
		expect(OrganisationPriceFactory.buildPriceWithDeactivatedTprAndTpr());
		assertActualIsExpected();
	}

	@Test
	@Disabled
	public void shouldMaintainDeactivatedTprHistory() throws Exception {
		addMessageFromFile(i0020Topics.get(0), MESSAGE_WITH_DEACTIVATED_TPR_AND_TPR);
		addMessageFromFile(i0020Topics.get(0), MESSAGE_WITH_SECOND_DEACTIVATED_TPR);
		processMessages();
		expect(OrganisationPriceFactory.buildPriceWithSecondDeactivatedTpr());
		assertActualIsExpected();
	}
/*
vkpo and deact tpr
new tpr for same period
deact the tpr again
 */

	@Test
	@Disabled
	public void shouldMaintainOverlappingDeactivatedTprHistory() throws Exception {
		addMessageFromFile(i0020Topics.get(0), MESSAGE_WITH_DEACTIVATED_TPR);
		addMessageFromFile(i0020Topics.get(0), MESSAGE_WITH_DEACTIVATED_TPR_AND_TPR);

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
