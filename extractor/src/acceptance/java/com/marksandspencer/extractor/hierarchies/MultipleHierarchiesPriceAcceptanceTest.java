package com.marksandspencer.extractor.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.MultipleHierarchyPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Multiple Hierarchies Price Acceptance Test")
public class MultipleHierarchiesPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_PRICELIST = "sample-price-pricelist.xml";

    private static final String FILENAME_PRICES_PRICELIST_2019 = "sample-price-pricelist-2019.xml";

    private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

    private static final String FILENAME_PRICES_ORGANISATION_2017 = "sample-price-organisation-2017.xml";

    private static final String FILENAME_PRICES_ORGANISATION_2018 = "sample-price-organisation-2018.xml";

    private static final String FILENAME_PRICES_ORGANISATION_OLD = "sample-price-organisation-old.xml";

    private static final String FILENAME_PRICES_STORE = "sample-price-store.xml";

    @Test
    @DisplayName("Should Save Price _ Price List Organisation")
    public void shouldSavePrice_PriceListOrganisation() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION);
        processMessages();
        expect(MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Prices _ Price List Old Organisation")
    public void shouldSavePrices_PriceListOldOrganisation() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_OLD);
        processMessages();
        expect(MultipleHierarchyPriceFactory.getPriceListAndOldOrganisationPrice());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Prices _ New Price List Old Organisations")
    public void shouldSavePrices_NewPriceListOldOrganisations() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_2017);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST_2019);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ORGANISATION_2018);
        processMessages();
        expect(MultipleHierarchyPriceFactory.getPriceListAndMultipleOrganisationPrices());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Price _ Price List Store")
    public void shouldSavePrice_PriceListStore() throws Exception {
        addI0165ToCollection();
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_PRICELIST);
        processMessages();
        expect(MultipleHierarchyPriceFactory.getPriceListAndStorePrice());
        assertActualIsExpected();
    }
}
