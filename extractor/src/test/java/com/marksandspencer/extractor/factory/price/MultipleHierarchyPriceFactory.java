package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

public class MultipleHierarchyPriceFactory extends AbstractPriceFactory {

    public static Price getPriceListAndOrganisationPrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getUpdatedPriceListAndOrganisationPrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithCurrentAndFutureDates();
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2019, new PriceInfoBuilder().build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getPriceListAndOldOrganisationPrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2017, new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017).build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getPriceListAndMultipleOrganisationPrices() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2019, new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                .validFrom(PriceValues.START_OF_2019)
                .idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
                .build());
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .build(),
                new PriceInfoBuilder()
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                        .build()
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getPriceListAndStorePrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        final PriceHierarchy storePriceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(PriceValues.STORE_ID, PriceValues.GLN,
                PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().isStorePrice().isTpr().messageId(PriceValues.MESSAGE_ID_STORE).idocNumber(null).buildForTpr());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, storePriceHierarchy, priceListPriceHierarchy);

    }

}
