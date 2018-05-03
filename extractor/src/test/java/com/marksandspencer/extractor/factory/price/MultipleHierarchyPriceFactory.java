package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

public class MultipleHierarchyPriceFactory extends AbstractPriceFactory {

    public static Price getPriceListAndOrganisationPrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(new PriceInfoBuilder().build());
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(new PriceInfoBuilder().build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getUpdatedPriceListAndOrganisationPrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithCurrentAndFutureDates();
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(new PriceInfoBuilder().build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getPriceListAndOldOrganisationPrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(new PriceInfoBuilder().build());
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017).build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getPriceListAndStorePrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(new PriceInfoBuilder().build());
        final PriceHierarchy storePriceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(PriceValues.STORE_ID, new PriceInfoBuilder().isStorePrice().isMarkdownPrice().messageId(PriceValues.MESSAGE_ID_STORE).build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, storePriceHierarchy, priceListPriceHierarchy);

    }

}
