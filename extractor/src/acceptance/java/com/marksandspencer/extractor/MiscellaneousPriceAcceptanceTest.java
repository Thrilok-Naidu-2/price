package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.FilteredPriceEventFactory;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldSaveFilteredPrices=true"})
public class MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_PRICELIST_DIRC = "sample-price-pricelist-dirc.xml";

    private static final String FILENAME_PRICES_ORGANISATION_EMPTY = "empty-price.xml";

    private static final String FILENAME_PRICES_ORGANISATION_EMPTY_MULTIPLE = "multiple-empty-price.xml";

    private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

    private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

    private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

    private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

    @Test
    public void shouldSaveDircMessage() throws Exception {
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

    @Test
    public void shouldSaveFilteredPriceForEmptyPrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY);
        processMessages();

        expect(OrganisationPriceFactory.buildPrice());
        FilteredPriceEvents expected = FilteredPriceEventFactory.buildFilteredPriceEventsForEmptyPriceInfo();
        assertForFilteredEvents(PriceValues.IDOC_NUMBER, expected);

        assertActualIsExpected();
    }

    @Test
    public void shouldSaveMultipleFilteredPricesForMultipleEmptyPrices() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_EMPTY_MULTIPLE);
        processMessages();
        FilteredPriceEvents expected = FilteredPriceEventFactory.buildFilteredPriceForMultipleEmptyPriceInfo();
        assertForFilteredEvents(PriceValues.IDOC_NUMBER, expected);
    }

}
