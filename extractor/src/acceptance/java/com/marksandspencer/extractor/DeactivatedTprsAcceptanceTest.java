package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class DeactivatedTprsAcceptanceTest extends AbstractPriceAcceptanceTest {

    private final String message_with_deactivated_tpr = "sample-price-org-deactivated-tpr.xml";

    private final String message_with_deactivated_tpr_and_tpr = "sample-price-org-deactivated-tpr-with-tpr.xml";

    private final String message_with_second_deactivated_tpr = "sample-price-org-second-deactivated-tpr.xml";

    private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

    private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

    private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

    private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

    @Test
    public void shouldSaveDeactivatedTprs() throws Exception {
        addMessageFromFile(i0020Topics.get(0), message_with_deactivated_tpr);
        processMessages();

        expect(OrganisationPriceFactory.buildPriceWithDeactivatedTpr());

        assertActualIsExpected();
    }

    @Test
    @Disabled
    public void shouldSaveDeactivatedTprAlongWithValidTpr() throws Exception {
        addMessageFromFile(i0020Topics.get(0), message_with_deactivated_tpr_and_tpr);
        processMessages();
        expect(OrganisationPriceFactory.buildPriceWithDeactivatedTprAndTpr());
        assertActualIsExpected();
    }

    @Test
    @Disabled
    public void shouldMaintainDeactivatedTprHistory() throws Exception {
        addMessageFromFile(i0020Topics.get(0), message_with_deactivated_tpr_and_tpr);
        addMessageFromFile(i0020Topics.get(0), message_with_second_deactivated_tpr);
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
        addMessageFromFile(i0020Topics.get(0), message_with_deactivated_tpr);
        addMessageFromFile(i0020Topics.get(0), message_with_second_deactivated_tpr);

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
}
