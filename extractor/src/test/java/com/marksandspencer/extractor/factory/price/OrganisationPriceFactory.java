package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

public class OrganisationPriceFactory extends AbstractPriceFactory {

    public static Price buildPrice() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, organisationPriceHierarchy);
    }

    public static Price buildMulticurrencyPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CURRENCY_EUR, new PriceInfoBuilder().build(), new PriceInfoBuilder().isMulticurrencyPrice().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildMulticurrencyPriceWithDifferentDateRanges() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CURRENCY_EUR,
                new PriceInfoBuilder()
                        .validTo(PriceValues.END_OF_2019)
                        .build(),
                new PriceInfoBuilder()
                        .isMulticurrencyPrice()
                        .validFrom(PriceValues.START_OF_2019)
                        .build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);

    }

}
