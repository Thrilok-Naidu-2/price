package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceByCurrencyFactory;
import com.marksandspencer.extractor.factory.PriceByUnitOfPriceFactory;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceInfoFactoryBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.datetime.InstantUtils;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PriceFactory {

    private static final LocalDate VALID_FROM_DATE_DEFAULT = LocalDate.parse("2017-05-12");

    private static final LocalDate VALID_TO_DATE_DEFAULT = LocalDate.parse("9999-12-31");

    private static final String PRODUCT_ID_DIRC = "000000000022335090";

    private static final Instant CREATED_TIMESTAMP_RETAIL_TPR = InstantUtils.fromIsoDateTime("2017-12-13T07:01:13Z");

    private static final LocalDate VALID_FROM_CREATED_TIMESTAMP_RETAIL_TPR = LocalDate.parse("2017-12-13");

    private static final String FIRST_DIRC_PRICE_MESSAGE_ID = "a9ad69ec3d6611e884f800001a80b5be";

    private static final String DIRC_PRICE_MESSAGE_ID = "bbdf526d558911e7b73900001a7602af";

    private static final String LAST_DIRC_PRICE_MESSAGE_ID = "cbdf526d558911e7b73900001a7602af";

    private static final String PRICELIST_MESSAGE_ID = "590DB8B204D00970E10080000A9044F0";

    private static final String AMOUNT_13 = "13.00";

    private static final BigDecimal AMOUNT_13_BIG_DECIMAL = new BigDecimal(AMOUNT_13);

    private static final BigDecimal AMOUNT_23 = new BigDecimal("23.00");

    private static final BigDecimal AMOUNT_43 = new BigDecimal("43.00");

    private static final BigDecimal AMOUNT_30 = new BigDecimal("30.00");

    private static final LocalDate VALID_FROM_DATE_1 = LocalDate.parse("2017-02-24");

    private static final LocalDate VALID_TO_DATE_1 = LocalDate.parse("2017-07-29");

    private static final LocalDate VALID_FROM_DATE_2 = LocalDate.parse("2017-07-30");

    private static final LocalDate VALID_TO_DATE_2 = LocalDate.parse("2017-08-29");

    private static final LocalDate VALID_FROM_DATE_3 = LocalDate.parse("2017-08-30");

    private static final LocalDate VALID_TO_DATE_3 = LocalDate.parse("2017-09-29");

    private static final LocalDate VALID_FROM_DATE_4 = LocalDate.parse("2017-09-30");

    private static final LocalDate VALID_FROM_DATE_5 = LocalDate.parse("2017-02-24");

    private static final LocalDate VALID_TO_DATE_5 = LocalDate.parse("2017-12-30");

    private static final LocalDate VALID_FROM_DATE_6 = LocalDate.parse("2017-05-14");

    private static final LocalDate VALID_TO_DATE_6 = LocalDate.parse("2017-05-17");

    private static final LocalDate VALID_FROM_DATE_7 = LocalDate.parse("2017-05-15");

    private static final LocalDate VALID_TO_DATE_7 = LocalDate.parse("2017-05-16");

    private static final LocalDate VALID_TO_DATE_8 = LocalDate.parse("2017-05-13");

    private static final LocalDate VALID_FROM_DATE_CREATED_TIMESTAMP = LocalDate.parse("2017-05-12");

    private static final PriceEnums.ConditionType PRICE_TYPE_INDICATOR_PROMOTIONAL = PriceEnums.ConditionType.TPR;

    private static final String NODE_ID_Z200 = "1000";

    private static final String NODE_ID_ORGANISATION = "1000";

    private static final String NODE_ID_Z205 = "05";

    private static final String STORE_ID = "2148";

    private static final String DIRC_AMOUNT = "1.00";

    private static final String DIRC_AMOUNT_20 = "20.00";

    private static final String DIRC_AMOUNT_30 = "30.00";

    private static final String DIRC_AMOUNT_10 = "10.00";

    private static final String DIRC_AMOUNT_40 = "40.00";

    private static final LocalDate VALID_TO_DATE_FROM_DIRC_1 = LocalDate.parse("2014-03-25");

    private static final LocalDate VALID_TO_DATE_TO_DIRC_1 = LocalDate.parse("2014-08-04");

    private static final LocalDate VALID_TO_DATE_FROM_DIRC_2 = LocalDate.parse("2014-08-05");

    private static final LocalDate VALID_TO_DATE_TO_DIRC_2 = LocalDate.parse("2017-06-12");

    private static final LocalDate VALID_TO_DATE_FROM_DIRC_3 = LocalDate.parse("2017-06-13");

    private static final LocalDate VALID_FROM_DATE_APR_12 = LocalDate.parse("2018-04-12");

    private static final LocalDate VALID_FROM_DATE_APR_13 = LocalDate.parse("2018-04-13");

    private static final LocalDate VALID_TO_DATE_APR_14 = LocalDate.parse("2018-04-14");

    private static final LocalDate VALID_TO_DATE_APR_15 = LocalDate.parse("2018-04-15");

    private static final LocalDate VALID_FROM_DATE_APR_16 = LocalDate.parse("2018-04-16");

    private static final LocalDate VALID_TO_DATE_APR_17 = LocalDate.parse("2018-04-17");

    private static final LocalDate VALID_FROM_DATE_APR_18 = LocalDate.parse("2018-04-18");

    private static final PriceEnums.ConditionType RETAIL = PriceEnums.ConditionType.RETAIL;

    private static final String CURRENCY_GBP = "GBP";

    private static final String CURRENCY_EUR = "EUR";

    private static final String UNIT_OF_PRICE_EA = "EA";

    private static final String NODE_ID_Z531 = "31";

    private static PriceInfo PRICE_INFO_FULL_PRICE = new PriceInfoBuilder().build();

    private static PriceInfo PRICE_INFO_FULL_PRICE_2 = new PriceInfoBuilder().amount(AMOUNT_13_BIG_DECIMAL).build();

    private static PriceInfo PRICE_INFO_MARKDOWN_PRICE = new PriceInfoBuilder().isTpr().build();

    private static PriceInfo PRICE_INFO_FULL_PRICE_WITH_MULTIPLE_CURRENCIES_IN_SAME_DATE_RANGE1 = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_DEFAULT).validTo(VALID_TO_DATE_8).amount(AMOUNT_30).lastUpdated(PriceValues.CREATED_TIMESTAMP_FUTURE_DAY).buildWithMultipleCurrencies();

    private static PriceInfo PRICE_INFO_FULL_PRICE_WITH_MULTIPLE_CURRENCIES_IN_SAME_DATE_RANGE2 = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_6).validTo(VALID_TO_DATE_6).amount(AMOUNT_23).lastUpdated(PriceValues.CREATED_TIMESTAMP_FUTURE_DAY).buildWithMultipleCurrencies();

    private static PriceInfo PRICE_INFO_FULL_PRICE_WITH_MULTIPLE_CURRENCIES_IN_SAME_DATE_RANGE3 = new PriceInfoBuilder().validFrom(VALID_FROM_DATE_7).validTo(VALID_TO_DATE_7).amount(AMOUNT_43).lastUpdated(PriceValues.CREATED_TIMESTAMP_MULTIPLE_CURRENCIES).buildWithMultipleCurrencies();

    private static Price buildPrice(final Instant createdTimestamp, final String nodeId, final String productId, final PriceHierarchy... priceHierarchies) {
        final Price price = new Price();
        price.setCreatedTimeStamp(createdTimestamp);
        price.setProductId(productId);
        price.setPriceHierarchies(Arrays.asList(priceHierarchies));
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setLastUpdatedNodeId(nodeId);
        return price;
    }

    private static Price buildPrice(final Instant createdTimestamp, String nodeId,  final PriceHierarchy... priceHierarchies) {
        final Price price = buildPrice(createdTimestamp, nodeId, PriceValues.ARTICLE_NUMBER, priceHierarchies);

        return price;
    }

    public static Price getWholesalePriceListPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildWholesalePriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PRICE_INFO_FULL_PRICE);
        return buildPrice(PriceValues.CREATED_TIMESTAMP, NODE_ID_Z531, priceHierarchy);
    }

    public static Price getPriceWithFullAndMarkdown() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PRICE_INFO_FULL_PRICE, PRICE_INFO_MARKDOWN_PRICE);
        return buildPrice(PriceValues.CREATED_TIMESTAMP, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price getPriceWithMainChainSite() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PRICE_INFO_FULL_PRICE);
        return buildPrice(PriceValues.CREATED_TIMESTAMP, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price getPriceWithMainChainAndMultipleCurrencies() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP, CURRENCY_EUR, Arrays.asList(PRICE_INFO_FULL_PRICE), Arrays.asList(PRICE_INFO_FULL_PRICE_2));
        return buildPrice(PriceValues.CREATED_TIMESTAMP, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price getPriceWithMultipleCurrenciesInSameDateRange() {
        final PriceInfoBuilder basePriceInfo = new PriceInfoBuilder();
        final PriceInfoBuilder basePriceInfo2 = new PriceInfoBuilder().amount(AMOUNT_13_BIG_DECIMAL);
        final PriceInfo oldPriceInfo = basePriceInfo.lastUpdated(PriceValues.CREATED_TIMESTAMP_PAST).build();
        final PriceInfo oldPriceInfo2 = basePriceInfo2.lastUpdated(PriceValues.CREATED_TIMESTAMP_PAST).build();
        final PriceHierarchy priceHierarchy1 = PriceHierarchyFactory.buildMulticurrencyPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP, CURRENCY_EUR, oldPriceInfo, oldPriceInfo2);
        final PriceHierarchy priceHierarchy2 = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP, CURRENCY_EUR, Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().amount(AMOUNT_13_BIG_DECIMAL).build()));
        return buildPrice(PriceValues.CREATED_TIMESTAMP, PriceValues.ARTICLE_NUMBER, priceHierarchy1, priceHierarchy2);
    }

    public static Price getPriceListAndOrganisationPrice() {
        final PriceHierarchy priceListPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PRICE_INFO_FULL_PRICE);
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PRICE_INFO_FULL_PRICE);

        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, NODE_ID_ORGANISATION, priceListPriceHierarchy, organisationPriceHierarchy);
    }

    public static Price getPriceListAndOutOfSequenceOrganisationPrice() {
        final PriceInfo mainchainPriceInfo = new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_DEFAULT)
                .validTo(VALID_TO_DATE_DEFAULT)
                .build();
        final PriceInfo outletPriceInfo = new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_DEFAULT)
                .validTo(VALID_TO_DATE_DEFAULT)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_PAST)
                .build();

        final PriceHierarchy mainchainPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_PAST, mainchainPriceInfo);
        final PriceHierarchy outletPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_PAST, outletPriceInfo);

        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP_PAST, NODE_ID_ORGANISATION, mainchainPriceHierarchy, outletPriceHierarchy);
    }

    public static Price getExistingPrice() {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceInfoFactoryBuilder.buildPriceInfoValidRelativeToToday(-10, 20));
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(NODE_ID_Z205,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true,
                        priceByCurrency)
        );
        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price getExistingPriceWithSameHierarchyType() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PriceInfoFactoryBuilder.buildPriceInfoValidRelativeToToday(-10, 20));
        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, NODE_ID_Z205, priceHierarchy);
    }

    public static Price getOrganisationPrice() {
        final PriceHierarchy organisationPriceHierarchy = PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PRICE_INFO_FULL_PRICE);
        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, NODE_ID_Z200, organisationPriceHierarchy);
    }

    public static Price getStorePrice() {
        final PriceInfo priceInfo = PriceInfoFactoryBuilder.buildStorePriceInfoList();
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP, priceInfo);
        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, STORE_ID, priceHierarchy);
    }

    public static Price getStorePriceWithMultipleCurrencies() {
        final PriceInfo priceInfo = PriceInfoFactoryBuilder.buildStorePriceInfoList();
        final PriceInfo alternateCurrencyPriceInfo = PriceInfoFactoryBuilder.buildStorePriceInfoList("2.10");
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyStorePriceHierarchy(STORE_ID, PriceValues.CREATED_TIMESTAMP, CURRENCY_EUR, priceInfo, alternateCurrencyPriceInfo);
        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, STORE_ID, priceHierarchy);
    }


    public static Price getStorePriceAndPriceList() {
        final PriceInfo priceInfo = PriceInfoFactoryBuilder.buildStorePriceInfoList();
        final PriceHierarchy storePriceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP, priceInfo);
        final PriceHierarchy mainchainPriceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP, PRICE_INFO_FULL_PRICE);

        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, NODE_ID_Z205, storePriceHierarchy, mainchainPriceHierarchy);
    }

    public static Price getPriceWithMainChainSiteAndRetailAndTpr() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP,
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_5) // 2017-02-24
                        .validTo(VALID_TO_DATE_5) // 2017-12-30
                        .amount(new BigDecimal(AMOUNT_13))
                        .priceTypeCondition(PRICE_TYPE_INDICATOR_PROMOTIONAL)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_1) // 2017-02-24
                        .validTo(VALID_TO_DATE_DEFAULT) // 9999-12-31
                        .amount(AMOUNT_23)
                        .build()
        );

        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, NODE_ID_Z205, priceHierarchy);
    }

    public static Price getExpectedPriceWithMainChainSiteAndRetailAndTpr() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP,
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_1) // 2017-02-24
                        .validTo(VALID_TO_DATE_5) // 2017-12-30
                        .amount(new BigDecimal(AMOUNT_13))
                        .priceTypeCondition(PRICE_TYPE_INDICATOR_PROMOTIONAL)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_TO_DATE_5.plus(1, ChronoUnit.DAYS)) // 2017-12-31
                        .validTo(VALID_TO_DATE_DEFAULT) // 9999-12-31
                        .amount(AMOUNT_23)
                        .build()
        );

        return PriceFactory.buildPrice(PriceValues.CREATED_TIMESTAMP, NODE_ID_Z205, priceHierarchy);
    }

    public static Price getPriceWithTimestampUpdatedValidityDatesWithMainChainSiteAndRetailAndTpr() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP,
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2018)
                        .validTo(VALID_TO_DATE_5)
                        .amount(new BigDecimal(AMOUNT_13))
                        .priceTypeCondition(PRICE_TYPE_INDICATOR_PROMOTIONAL)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_1)
                        .validTo(VALID_TO_DATE_DEFAULT)
                        .amount(AMOUNT_23)
                        .build()
        );

        return PriceFactory.buildPrice(CREATED_TIMESTAMP_RETAIL_TPR, NODE_ID_Z205, priceHierarchy);
    }

    public static Price getPriceWithDirc() {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(
                new PriceInfoBuilder()
                        .validFrom(VALID_TO_DATE_FROM_DIRC_1)
                        .validTo(VALID_TO_DATE_TO_DIRC_1)
                        .amount(new BigDecimal(DIRC_AMOUNT))
                        .priceTypeCondition(RETAIL)
                        .markdownIndicator(false)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC)
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_TO_DATE_FROM_DIRC_2)
                        .validTo(VALID_TO_DATE_TO_DIRC_2)
                        .amount(new BigDecimal(DIRC_AMOUNT))
                        .priceTypeCondition(RETAIL)
                        .markdownIndicator(false)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC)
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_TO_DATE_FROM_DIRC_3)
                        .validTo(VALID_TO_DATE_DEFAULT)
                        .amount(new BigDecimal(DIRC_AMOUNT))
                        .priceTypeCondition(RETAIL)
                        .markdownIndicator(false)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC)
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build()
        );
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(NODE_ID_Z205, PriceValues.CREATED_TIMESTAMP_DIRC, PriceEnums.Level.PRICELIST,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, priceByCurrency)
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_DIRC, PRODUCT_ID_DIRC, priceHierarchy);
    }

    public static Price getPriceWithDircAndModi() {
        final List<PriceInfo> mergedPriceInfo = new ArrayList<>();
        mergedPriceInfo.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_12)
                .validTo(VALID_FROM_DATE_APR_12)
                .amount(new BigDecimal(DIRC_AMOUNT_20))
                .priceTypeCondition(RETAIL)
                .markdownIndicator(false)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC.minus(2, ChronoUnit.MINUTES))
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());
        mergedPriceInfo.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_13)
                .validTo(VALID_TO_DATE_APR_15)
                .amount(new BigDecimal(DIRC_AMOUNT_10))
                .priceTypeCondition(PriceEnums.ConditionType.TPR)
                .markdownIndicator(false)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .promotion(PriceValues.PROMOTION)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC)
                .messageId(LAST_DIRC_PRICE_MESSAGE_ID)
                .build());
        mergedPriceInfo.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_16)
                .validTo(VALID_TO_DATE_DEFAULT)
                .amount(new BigDecimal(DIRC_AMOUNT_30))
                .priceTypeCondition(RETAIL)
                .markdownIndicator(false)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC.minus(2, ChronoUnit.MINUTES))
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());

        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForMergedPriceInfo(mergedPriceInfo,
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_APR_12)
                        .validTo(VALID_TO_DATE_APR_14)
                        .amount(new BigDecimal(DIRC_AMOUNT_20))
                        .priceTypeCondition(RETAIL)
                        .markdownIndicator(false)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC.minus(2, ChronoUnit.MINUTES))
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_APR_13)
                        .validTo(VALID_TO_DATE_APR_15)
                        .amount(new BigDecimal(DIRC_AMOUNT_10))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .markdownIndicator(false)
                        .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                        .promotion(PriceValues.PROMOTION)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC)
                        .messageId(LAST_DIRC_PRICE_MESSAGE_ID)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_TO_DATE_APR_15)
                        .validTo(VALID_TO_DATE_DEFAULT)
                        .amount(new BigDecimal(DIRC_AMOUNT_30))
                        .priceTypeCondition(RETAIL)
                        .markdownIndicator(false)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC.minus(2, ChronoUnit.MINUTES))
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build()
        );

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST, PriceValues.CREATED_TIMESTAMP_DIRC, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, priceByCurrency)
        );
        priceHierarchy.setLevel(PriceEnums.Level.ORGANISATION);
        priceHierarchy.setNodeId(NODE_ID_ORGANISATION);
        return buildPrice(PriceValues.CREATED_TIMESTAMP_DIRC, NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price getPriceWithModiAndDirc() {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_APR_12)
                        .validTo(VALID_FROM_DATE_APR_12)
                        .amount(new BigDecimal(DIRC_AMOUNT_20))
                        .priceTypeCondition(RETAIL)
                        .markdownIndicator(false)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_APR_13)
                        .validTo(VALID_TO_DATE_APR_15)
                        .amount(new BigDecimal(DIRC_AMOUNT_10))
                        .priceTypeCondition(PriceEnums.ConditionType.TPR)
                        .markdownIndicator(false)
                        .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                        .promotion(PriceValues.PROMOTION)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(VALID_FROM_DATE_APR_18)
                        .validTo(VALID_TO_DATE_DEFAULT)
                        .amount(new BigDecimal(DIRC_AMOUNT_40))
                        .priceTypeCondition(RETAIL)
                        .markdownIndicator(false)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                        .messageId(DIRC_PRICE_MESSAGE_ID)
                        .build()
        );

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, priceByCurrency)
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY, NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price getPriceWithDircModiAndDirc() {

        final List<PriceInfo> vkp0PriceInfoList = new ArrayList<>();
        vkp0PriceInfoList.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_12)
                .validTo(VALID_FROM_DATE_APR_12)
                .amount(new BigDecimal(DIRC_AMOUNT_20))
                .priceTypeCondition(RETAIL)
                .markdownIndicator(false)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKP0)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());
        vkp0PriceInfoList.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_18)
                .validTo(VALID_TO_DATE_DEFAULT)
                .amount(new BigDecimal(DIRC_AMOUNT_40))
                .priceTypeCondition(RETAIL)
                .markdownIndicator(false)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKP0)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());
        final List<PriceInfo> vka0PriceInfoList = new ArrayList<>();
        vka0PriceInfoList.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_13)
                .validTo(VALID_TO_DATE_APR_15)
                .amount(new BigDecimal(DIRC_AMOUNT_10))
                .priceTypeCondition(PriceEnums.ConditionType.TPR)
                .markdownIndicator(false)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .promotion(PriceValues.PROMOTION)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());
        final List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
        mergedPriceInfoList.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_12)
                .validTo(VALID_FROM_DATE_APR_12)
                .amount(new BigDecimal(DIRC_AMOUNT_20))
                .priceTypeCondition(RETAIL)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKP0)
                .markdownIndicator(false)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());
        mergedPriceInfoList.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_13)
                .validTo(VALID_TO_DATE_APR_15)
                .amount(new BigDecimal(DIRC_AMOUNT_10))
                .priceTypeCondition(PriceEnums.ConditionType.TPR)
                .markdownIndicator(false)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .promotion(PriceValues.PROMOTION)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());
        mergedPriceInfoList.add(new PriceInfoBuilder()
                .validFrom(VALID_FROM_DATE_APR_18)
                .validTo(VALID_TO_DATE_DEFAULT)
                .amount(new BigDecimal(DIRC_AMOUNT_40))
                .priceTypeCondition(RETAIL)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKP0)

                .markdownIndicator(false)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY)
                .messageId(DIRC_PRICE_MESSAGE_ID)
                .build());

        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWhenVkp0IsDifferentFromMergedLayer(vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, priceByCurrency)
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_DIRC_FUTURE_DAY, NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price getPriceWithUom(final PriceEnums.UnitOfPrice uom, final boolean active, String articleNumber) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(new PriceInfoBuilder().build());
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(uom, active,
                        priceByCurrency
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.NODE_ID_ORGANISATION, articleNumber, priceHierarchy);

    }

    public static Price getPriceWithUomWithAveragePrice(final PriceEnums.UnitOfPrice uom, final boolean active, String articleNumber) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(new PriceInfoBuilder().buildForCatchweightProduct());
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(uom, active,
                        priceByCurrency
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018,  PriceValues.NODE_ID_ORGANISATION, articleNumber, priceHierarchy);

    }

    public static Price getPriceWithUomWithNotDefinedAveragePrice(final PriceEnums.UnitOfPrice uom, final boolean active, String articleNumber) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(new PriceInfoBuilder().averageAmount(PriceEnums.NOT_DEFINED).buildForCatchweightProduct());
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(uom, active,
                        priceByCurrency
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.NODE_ID_ORGANISATION, articleNumber, priceHierarchy);

    }

    public static Price getPriceWithEaAndKgmUoms(String articleNumber) {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false,
                        PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(new PriceInfoBuilder().build())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true,
                        PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(new PriceInfoBuilder().build())
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.NODE_ID_ORGANISATION, articleNumber, priceHierarchy);
    }

    public static Price getPriceWithEaAndKgmUomsForCatchweightProduct() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true,
                        PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(new PriceInfoBuilder().averageAmount(PriceValues.AVERAGE_AMOUNT).buildForCatchweightProduct())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, false,
                        PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(new PriceInfoBuilder().build())
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.NODE_ID_ORGANISATION, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, priceHierarchy);
    }

    public static Price getPriceWithMultipleCurrenciesInDifferentDateRange() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy("Z205", PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceEnums.Level.PRICELIST,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true,
                        PriceByCurrencyFactory.buildPriceByCurrency("GBP", PriceInfoFactoryBuilder.buildPriceInfo()),
                        PriceByCurrencyFactory.buildPriceByCurrency("EUR", PriceInfoFactoryBuilder.buildAlternativePriceInfo())
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_FUTURE, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price getPriceWithNodeIdAndValidityDates(final String nodeId, final LocalDate validFrom, final LocalDate validTo) {
        final Instant messageTimestamp = DateUtils.parseLocalDateToInstant(validFrom);
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(nodeId, messageTimestamp, PriceEnums.Level.PRICELIST,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true,
                        PriceByCurrencyFactory.buildPriceByCurrency("GBP", new PriceInfoBuilder()
                                .validFrom(validFrom)
                                .validTo(validTo)
                                .build()
                        )
                )
        );
        return buildPrice(messageTimestamp, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static GlnToSapSiteCodeCache getGlnToSapSiteCodeCache(String nodeId, String value) {
        GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache.setId(nodeId);
        glnToSapSiteCodeCache.setValue(value);
        return glnToSapSiteCodeCache;
    }


}
