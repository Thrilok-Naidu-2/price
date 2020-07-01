package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Miscellaneous Price Acceptance Test")
public class MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_PRICELIST_DIRC = "sample-price-pricelist-dirc.xml";

    private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

    private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

    private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

    private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

    private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

    @Test
    @DisplayName("Should Save Dirc Message")
    public void shouldSaveDircMessage() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST_DIRC);
        processMessages();
        expect(PriceListPriceFactory.buildPrice());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Dirc And Modi Price")
    public void shouldSaveDircAndModiPrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);
        processMessages();
        expect(PriceFactory.getPriceWithDircAndModi());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Modi And Dirc Price")
    public void shouldSaveModiAndDircPrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MODI_PRICELIST2);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DIRC_PRICELIST2);
        processMessages();
        expect(PriceFactory.getPriceWithModiAndDirc());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Dirc Modi And Dirc Price")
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
    @DisplayName("Should Ignore Empty Price And Save Next Price")
    public void shouldIgnoreEmptyPriceAndSaveNextPrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY);
        processMessages();
        expect(OrganisationPriceFactory.buildPrice());
        assertActualIsExpected();
    }
}
