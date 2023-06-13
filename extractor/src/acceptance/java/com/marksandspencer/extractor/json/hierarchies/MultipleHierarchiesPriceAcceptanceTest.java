package com.marksandspencer.extractor.json.hierarchies;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.MultipleHierarchyPriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@Disabled
@TestPropertySource(properties = {
        "spring.kafka.listeningInterface=i2789"
        })
public class MultipleHierarchiesPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_PRICELIST = BASE_DIRECTORY + "/sample-price-pricelist.json";

    private static final String FILENAME_PRICES_PRICELIST_2019 = BASE_DIRECTORY + "/sample-price-pricelist-2019.json";

    private static final String FILENAME_PRICES_ORGANISATION = BASE_DIRECTORY + "/sample-price-organisation.json";

    private static final String FILENAME_PRICES_ORGANISATION_2017 = BASE_DIRECTORY + "/sample-price-organisation-2017.json";

    private static final String FILENAME_PRICES_ORGANISATION_2018 = BASE_DIRECTORY + "/sample-price-organisation-2018.json";

    private static final String FILENAME_PRICES_ORGANISATION_OLD = BASE_DIRECTORY + "/sample-price-organisation-old.json";


    @Test
    public void shouldSavePrice_PriceListOrganisation() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_ORGANISATION);

        processMessages();

        expect(MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice());

        assertActualIsExpected();
    }

    @Test
    public void shouldSavePrices_PriceListOldOrganisation() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_ORGANISATION_OLD);
        processMessages();

        expect(MultipleHierarchyPriceFactory.getPriceListAndOldOrganisationPrice());

        assertActualIsExpected();
    }

    @Test
    public void shouldSavePrices_NewPriceListOldOrganisations() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_ORGANISATION_2017);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST_2019);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_ORGANISATION_2018);
        processMessages();

        expect(MultipleHierarchyPriceFactory.getPriceListAndMultipleOrganisationPrices());

        assertActualIsExpected();
    }

    @Test
    public void shouldSavePrice_PriceListStore() throws Exception {
        addI0165ToCollection();
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_PRICELIST);
        processMessages();

        expect(MultipleHierarchyPriceFactory.getPriceListAndStorePrice());

        assertActualIsExpected();
    }

}
