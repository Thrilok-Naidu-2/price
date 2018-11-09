package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.util.Arrays;

public class OrganisationPriceFactory extends AbstractPriceFactory {

    public static Price buildPrice() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, organisationPriceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfo() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, organisationPriceHierarchy);
    }

	public static Price buildMulticurrencyPrice() {
		final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().isMulticurrencyPrice().build()));
		return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
	}

    public static Price buildMulticurrencyPriceWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().isMulticurrencyPrice().build()));
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildMulticurrencyPriceWithDifferentDateRanges() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.CURRENCY_EUR,
                Arrays.asList(
                        new PriceInfoBuilder()
                            .validFrom(PriceValues.START_OF_2017)
                            .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                            .build()
                ),
                Arrays.asList(
                        new PriceInfoBuilder()
                            .isMulticurrencyPrice()
                            .validFrom(PriceValues.START_OF_2018)
                            .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                            .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER, priceHierarchy);

    }

    public static Price buildUpdatedMulticurrencyPriceWithDifferentDateRanges() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(
                        new PriceInfoBuilder()
                            .validFrom(PriceValues.START_OF_2020)
                            .build()
                ), Arrays.asList(
                    new PriceInfoBuilder()
                            .isMulticurrencyPrice()
                            .validFrom(PriceValues.START_OF_2019)
                            .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);

    }

    public static Price buildPriceWithMultipleCurrencyAndSingleExistingCurrency() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceWithMultipleCurrencyAndSingleExistingCurrencyHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
              Arrays.asList(
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2019)
                                .build()
                ),
                Arrays.asList(
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2020)
                                .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);

    }

    public static Price buildPriceWithSingleCurrencyAndMultipleExistingCurrencies() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceWithSingleCurrencyAndMultipleExistingCurrenciesHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                Arrays.asList(
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2017)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build()
                ),
                Arrays.asList(
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2018)
                                .build()
                )

        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);

    }
    public static Price buildPriceWithDifferentCurrencyTypeThanExisting() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildSingleCurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
               Arrays.asList(
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2018)

                                .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);

    }

}
