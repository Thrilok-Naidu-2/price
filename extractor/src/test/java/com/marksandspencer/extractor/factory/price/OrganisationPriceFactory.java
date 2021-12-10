package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceByCurrencyFactory;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OrganisationPriceFactory extends AbstractPriceFactory {

    public static Price buildPrice() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, organisationPriceHierarchy);
    }

    public static Price buildPriceWithDeactivatedTpr() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrgPriceHierarchyWithDeactivatedTpr(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().buildForDeactivatedTpr(PriceValues.PROMOTION)));
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, organisationPriceHierarchy);
    }

    public static Price buildPriceWithDeactivatedTprAndTpr() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrgPriceHierarchyWithDeactivatedTprAndTpr(
                PriceValues.CREATED_TIMESTAMP_START_OF_2018, Arrays.asList(new PriceInfoBuilder().validTo(PriceValues.END_OF_2019).build(),
                        new PriceInfoBuilder().validFrom(PriceValues.START_OF_2021).build()),
                Arrays.asList(new PriceInfoBuilder().validFrom(PriceValues.START_OF_2020).validTo(PriceValues.END_OF_2020).promotion(PriceValues.PROMOTION_2).buildForTpr()),
                Arrays.asList(new PriceInfoBuilder().validTo(PriceValues.END_OF_2019).build(),
                        new PriceInfoBuilder().validFrom(PriceValues.START_OF_2020).validTo(PriceValues.END_OF_2020).promotion(PriceValues.PROMOTION_2).buildForTpr(),
                        new PriceInfoBuilder().validFrom(PriceValues.START_OF_2021).build()),
                Arrays.asList(new PriceInfoBuilder().buildForDeactivatedTpr(PriceValues.PROMOTION)));
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, organisationPriceHierarchy);
    }

    public static Price buildPriceWithSecondDeactivatedTpr() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrgPriceHierarchyWithDeactivatedTprAndTpr(
                PriceValues.CREATED_TIMESTAMP_START_OF_2018, Arrays.asList(new PriceInfoBuilder().build()),
                new ArrayList<>(),
                Arrays.asList(new PriceInfoBuilder().build()),
                Arrays.asList(new PriceInfoBuilder().buildForDeactivatedTpr(PriceValues.PROMOTION), new PriceInfoBuilder().validFrom(PriceValues.START_OF_2020).validTo(PriceValues.END_OF_2020).buildForDeactivatedTpr(PriceValues.PROMOTION_2)));
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS), PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, organisationPriceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfo() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, organisationPriceHierarchy);
    }

    public static Price buildMulticurrencyPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().isMulticurrencyPrice().build()));
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price buildMulticurrencyPriceWithReversedOrder() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().isMulticurrencyPrice().build()));
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price buildMulticurrencyPriceWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().isMulticurrencyPrice().build()));
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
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
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildMixedCurrencies() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMixedCurrencies(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2018)
                                .validTo(PriceValues.END_OF_2018)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build()
                ),
                Arrays.asList(
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2017)
                                .validTo(PriceValues.END_OF_2017)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build(),
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2019)
                                .validTo(PriceValues.END_OF_2019)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                                .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                                .build(),
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2020)
                                .validTo(PriceValues.END_OF_TIME)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                                .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildMixedCurrenciesWithExistingPriceInGbp() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMixedCurrenciesWithExistingPriceInGbp(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.CURRENCY_EUR,
                Arrays.asList(
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2018)
                                .validTo(PriceValues.END_OF_2018)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build(),
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2019)
                                .validTo(PriceValues.END_OF_2019)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2016)
                                .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                                .build()
                ),
                Arrays.asList(
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2017)
                                .validTo(PriceValues.END_OF_2017)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build(),
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2019)
                                .validTo(PriceValues.END_OF_TIME)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                                .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildUpdatedMixedCurrenciesWithExistingPriceInGbp() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMixedCurrencies(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2018)
                                .validTo(PriceValues.END_OF_2018)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build(),
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2019)
                                .validTo(PriceValues.END_OF_2019)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2016)
                                .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                                .build()
                ),
                Arrays.asList(
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2017)
                                .validTo(PriceValues.END_OF_2017)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build(),
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2019)
                                .validTo(PriceValues.END_OF_2019)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                                .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                                .build(),
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2020)
                                .validTo(PriceValues.END_OF_TIME)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                                .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }


    public static Price buildMixedCurrenciesWithNoExistingPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMixedCurrencies(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(
                        new PriceInfoBuilder()
                                .isMulticurrencyPrice()
                                .validFrom(PriceValues.START_OF_2018)
                                .validTo(PriceValues.END_OF_2018)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build()
                ),
                Arrays.asList(
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2017)
                                .validTo(PriceValues.END_OF_2017)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                                .build(),
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2019)
                                .validTo(PriceValues.END_OF_2019)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                                .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                                .build(),
                        new PriceInfoBuilder()
                                .validFrom(PriceValues.START_OF_2020)
                                .validTo(PriceValues.END_OF_TIME)
                                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                                .build()
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildMixedCurrenciesWithVka0() {

        List<PriceInfo> vka0PriceInfoList = Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2018)
                        .validTo(PriceValues.END_OF_2018)
                        .isTpr()
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .build()
        );
        List<PriceInfo> vkp0PriceInfoList = new ArrayList<>();


        final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(vkp0PriceInfoList, vka0PriceInfoList, vka0PriceInfoList);

        vka0PriceInfoList = Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2018)
                        .validTo(PriceValues.END_OF_2018)
                        .isTpr()
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .build()
        );
        vkp0PriceInfoList = Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2017)
                        .validTo(PriceValues.END_OF_2017)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .validTo(PriceValues.END_OF_TIME)
                        .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .build()
        );

        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2017)
                        .validTo(PriceValues.END_OF_2017)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2018)
                        .validTo(PriceValues.END_OF_2018)
                        .isTpr()
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .validTo(PriceValues.END_OF_TIME)
                        .amount(new BigDecimal(PriceValues.AVERAGE_AMOUNT2))
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .build()
        );
        final PriceByCurrency euroPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY_EUR, vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);


        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMixedUpCurrenciesWithVka0(PriceValues.CREATED_TIMESTAMP_START_OF_2017, gbpPriceByCurrency, euroPriceByCurrency);
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildUpdatedMulticurrencyPriceWithDifferentDateRanges() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMixedCurrencies(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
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
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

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
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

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
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildPriceWithDifferentCurrencyTypeThanExisting() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMixedCurrencies(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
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
                                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                                .build()
                )

        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

}
