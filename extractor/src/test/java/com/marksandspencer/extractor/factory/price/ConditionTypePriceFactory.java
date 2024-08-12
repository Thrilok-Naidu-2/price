package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConditionTypePriceFactory extends AbstractPriceFactory {

    public static Price buildSingleVka0Price() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validTo(PriceValues.END_OF_2018)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildSingleVka0JsonPrice() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validTo(PriceValues.END_OF_2018)
                .buildForTprWithWasPrice();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildShortenedVka0Price(final int shortenedDays) {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                .isTpr()
                .validTo(PriceValues.END_OF_2018.minusDays(shortenedDays))
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0Prices() {

        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .build();

        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }


    public static Price buildVka0PricesForTpr() {

        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .buildForTpr();

        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .buildForTpr();

        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }


    public static Price buildVka0PriceFrom2017() {

        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PriceFrom2017ForTpr() {

        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PriceFrom2017And20182019() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final PriceInfo vka0PriceInfo20182019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.END_OF_2018)
                .validTo(PriceValues.START_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo20182019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo20182019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PriceFrom2017And20182019ForTpr() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final PriceInfo vka0PriceInfo20182019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.END_OF_2018)
                .validTo(PriceValues.START_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo20182019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo20182019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }


    public static Price buildVka0PricesWithNewPromotionFor2018() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PricesWithNewPromotionFor2018ForTpr() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PricesWithNewPromotionFor2019() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PricesWithNewPromotionFor2019ForTpr() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST,  priceHierarchy);
    }

    public static Price buildVka0PricesWithNewPromotionFor2020() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PricesWithNewPromotionFor2020PriceForTpr() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }


    public static Price buildVka0PricesWithNewPromotionFor2020ForTpr() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PricesWithReusedPromotionIn2020() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();
        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2021)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2021,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2021, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PricesWithReusedPromotionIn2020ForTpr() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr(PriceValues.PROMOTION_2)
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();
        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2021)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2021,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2021, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PriceFrom2017And2018And2020() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();

        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0PriceFrom2017And2018And2020For() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();

        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST,  priceHierarchy);
    }

    public static Price buildVka0PriceFrom2017And2018And2020ForTpr() {
        final PriceInfo vka0PriceInfo2017 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .buildForTpr();

        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final PriceInfo vka0PriceInfo2020 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2020)
                .buildForTpr();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2020);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2020);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2020,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2020, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildShortenedVkp0Price(final int validForDays) {
        final PriceInfo shortenedPriceInfo = new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                .validTo(PriceValues.START_OF_2018.plusDays(validForDays - 1))
                .build();

        final PriceInfo newPriceInfo = new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                .validFrom(PriceValues.START_OF_2018.plusDays(validForDays))
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(shortenedPriceInfo, newPriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(shortenedPriceInfo, newPriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST,  priceHierarchy);
    }

    public static Price buildSingleVkp0Price() {
        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder().messageId(PriceValues.MESSAGE_ID_2019).markdownIndicator(PriceValues.MARKDOWN_INDICATOR_TRUE).build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vkp0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0AndVkp0Price() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder().build();

        final PriceInfo mergedVkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo, mergedVkp0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0AndVkp0PriceWithSameDateRange() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .validTo(PriceValues.END_OF_2018)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0BeforeVkp0AndValidToAfterVkp0ValidFrom() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final PriceInfo mergedVkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo1);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo, mergedVkp0PriceInfo1);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );


        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0WithDateRangeAcrossMultipleVkp0s() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2019)
                .build();

        final PriceInfo vkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final PriceInfo mergedVkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .build();

        final PriceInfo mergedVkp0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo1, vkp0PriceInfo2);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(mergedVkp0PriceInfo1, vka0PriceInfo, mergedVkp0PriceInfo2);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );


        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0WithFromDateEqualToVkp0AndToDateBeforeVkP0() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final PriceInfo mergedVkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo, mergedVkp0PriceInfo1);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );


        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildVka0WithToDateBeforeVkp0AndFromDateAfterVkP0() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final PriceInfo mergedVkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.START_OF_2018.minus(1, ChronoUnit.DAYS))
                .build();

        final PriceInfo mergedVkp0PriceInfo2 = new PriceInfoBuilder()
                // .isTpr()
                .validFrom(PriceValues.END_OF_2018.plus(1, ChronoUnit.DAYS))
                .validTo(PriceValues.END_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(mergedVkp0PriceInfo1, vka0PriceInfo, mergedVkp0PriceInfo2);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );


        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST,  priceHierarchy);
    }

    public static Price buildMultipleVka0PricesOnVkp0Price() {
        final PriceInfo vka0PriceInfo1 = new PriceInfoBuilder()
                .isTpr()
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vka0PriceInfo2 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .build();

        final PriceInfo mergedVkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .build();

        final PriceInfo mergedVkp0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo1, vka0PriceInfo2);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(mergedVkp0PriceInfo1, vka0PriceInfo1, vka0PriceInfo2, mergedVkp0PriceInfo2);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildNewVkp0OverEntireDateRangeOfOldVka0AndVkp0() {

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .messageId(PriceValues.MESSAGE_ID_2019)
                .markdownIndicator(PriceValues.MARKDOWN_INDICATOR_TRUE)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vkp0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);

    }

    public static Price buildOverLappingVkA0() {
        final PriceInfo vka0PriceInfo1 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.START_OF_2018)
                .build();

        final PriceInfo vka0PriceInfo2 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_TIME)
                .build();


        final PriceInfo mergedVkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_TIME)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo1, vka0PriceInfo2);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo1, vka0PriceInfo2,  mergedVkp0PriceInfo1);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);

    }

    public static Price buildOverLappingVkA0WithWasPrice() {
        final PriceInfo vka0PriceInfo1 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.START_OF_2018)
                .foodsLastRetailPrice(new BigDecimal(PriceValues.FOODS_LAST_RETAIL_PRICE))
                .build();

        final PriceInfo vka0PriceInfo2 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .foodsLastRetailPrice(new BigDecimal(PriceValues.FOODS_LAST_RETAIL_PRICE))
                .build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_TIME)
                .build();


        final PriceInfo mergedVkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_TIME)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo1, vka0PriceInfo2);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo1, vka0PriceInfo2,  mergedVkp0PriceInfo1);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);

    }

    public static Price buildVkp0OverLappingVka0() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                .build();


        final PriceInfo vkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .amount(new BigDecimal(PriceValues.AMOUNT_TPR))
                .messageId(PriceValues.MESSAGE_ID_2019)
                .build();
        final PriceInfo vkp0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_TIME)
                .messageId(PriceValues.MESSAGE_ID_2019)
                .build();




        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo1, vkp0PriceInfo2);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo, vkp0PriceInfo2);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);

    }

    public static Price buildSingleZmspPrice() {
        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder().messageId(PriceValues.MESSAGE_ID_2019).isZmspPrice().build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vkp0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyForZmsp(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ZMSP_PRICE_LIST, priceHierarchy);
    }

    public static Price buildShortenedZmspPrice(final int validForDays) {
        final PriceInfo shortenedPriceInfo = new PriceInfoBuilder()
                .isZmspPrice()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                .validTo(PriceValues.START_OF_2018.plusDays(validForDays - 1))
                .build();

        final PriceInfo newPriceInfo = new PriceInfoBuilder()
                .isZmspPrice()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                .validFrom(PriceValues.START_OF_2018.plusDays(validForDays))
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(shortenedPriceInfo, newPriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(shortenedPriceInfo, newPriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyForZmsp(PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_ZMSP_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPricesForDeactivatedTpr() {

        final PriceInfo vkp0PriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2020)
                .build();
        final PriceInfo vkp0PriceInfo2018 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2021)
                .validTo(PriceValues.END_OF_TIME)
                .build();

        final PriceInfo vka0PriceInfo2018 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .buildForTpr();

        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .buildForTpr();

        final PriceInfo mergedPriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .build();
        final PriceInfo mergedPriceInfo2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo2017, vkp0PriceInfo2018);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2018, vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(mergedPriceInfo2017, vka0PriceInfo2018, vka0PriceInfo2019, mergedPriceInfo2020, vkp0PriceInfo2018);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2017,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceAfterSingleDeactivatedTpr() {

        Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_START_OF_2017.plus(1, ChronoUnit.DAYS);
        final PriceInfo vkp0PriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo2021 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2021)
                .validTo(PriceValues.END_OF_TIME)
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo mergedPriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo mergedPriceInfo2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(lastUpdated)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo2017, vkp0PriceInfo2020, vkp0PriceInfo2021);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(mergedPriceInfo2017, vka0PriceInfo2019, mergedPriceInfo2020, vkp0PriceInfo2021);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(lastUpdated,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(lastUpdated, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceAfterSingleDeactivatedTprForOos() {

        Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_START_OF_2017.plus(1, ChronoUnit.DAYS);
        final PriceInfo vkp0PriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo2018 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                .build();
        final PriceInfo vkp0PriceInfo2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo2021 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2021)
                .validTo(PriceValues.END_OF_TIME)
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo mergedPriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo mergedPriceInfo2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(lastUpdated)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo2017, vkp0PriceInfo2018, vkp0PriceInfo2020, vkp0PriceInfo2021);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(mergedPriceInfo2017, vka0PriceInfo2019, mergedPriceInfo2020, vkp0PriceInfo2021);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(lastUpdated,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(lastUpdated, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }


    public static Price buildPriceAfterSingleDeactivatedTprWithTprInfo() {

        Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_START_OF_2017.plus(1, ChronoUnit.DAYS);
        final PriceInfo vkp0PriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo2021 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2021)
                .validTo(PriceValues.END_OF_TIME)
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo vka0PriceInfo2019 = new PriceInfoBuilder()
                .isTpr()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .lastUpdated(lastUpdated)
                .buildForTpr();

        final PriceInfo mergedPriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo mergedPriceInfo2020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(lastUpdated)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo2017, vkp0PriceInfo2020, vkp0PriceInfo2021);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo2019);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(mergedPriceInfo2017, vka0PriceInfo2019, mergedPriceInfo2020, vkp0PriceInfo2021);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(lastUpdated,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(lastUpdated, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceAfterAllFutureTprsAreDeactivated() {

        Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_START_OF_2017.plus(2, ChronoUnit.DAYS);
        final PriceInfo vkp0PriceInfo2017 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2020)
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo2021 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2021)
                .validTo(PriceValues.END_OF_TIME)
                .lastUpdated(lastUpdated)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo2017, vkp0PriceInfo2021);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vkp0PriceInfo2017, vkp0PriceInfo2021);
        final List<PriceInfo> vka0PriceInfoList = Collections.emptyList();

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(lastUpdated,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(lastUpdated, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWhenTprInHighPriorityListIsInvalid() {

        Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_DEACTIVATED_TPR_3;
        final PriceInfo vkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR1)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_TPR1)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DEACTIVATED_TPR_1)
                .build();
        final PriceInfo vkp0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR2)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_TPR2)
                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                .lastUpdated(lastUpdated)
                .build();
        final PriceInfo vkp0PriceInfo3 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR3)
                .validTo(PriceValues.VALID_TO)
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo vka0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR4)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_TPR3)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DEACTIVATED_TPR_2)
                .isTpr()
                .build();

        final PriceInfo vka0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR3)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_TPR4)
                .isTpr()
                .lastUpdated(lastUpdated)
                .build();


        final PriceInfo mergedPriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR2)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_TPR5)
                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo mergedPriceInfo3 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR5)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_TPR2)
                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                .lastUpdated(lastUpdated)
                .build();

        final PriceInfo mergedPriceInfo4 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_TPR6)
                .validTo(PriceValues.VALID_TO)
                .lastUpdated(lastUpdated)
                .build();


        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo1, vkp0PriceInfo2, vkp0PriceInfo3);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo1, vka0PriceInfo2);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vkp0PriceInfo1, mergedPriceInfo2, vka0PriceInfo1, mergedPriceInfo3, vka0PriceInfo2, mergedPriceInfo4);


        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(lastUpdated,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(lastUpdated, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceForLongRunningTpr() {

        Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_DEACTIVATED_TPR_SC2_2;
        final PriceInfo vkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_SC2_TPR1)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_SC2_TPR1)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DEACTIVATED_TPR_SC2_3)
                .build();
        final PriceInfo vkp0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_SC2_TPR2)
                .validTo(PriceValues.VALID_TO)
                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                .lastUpdated(lastUpdated)
                .build();


        final PriceInfo vka0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_SC2_TPR3)
                .validTo(PriceValues.VALID_TO_DEACTIVATED_SC2_TPR2)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_DEACTIVATED_TPR_SC2_4)
                .isTpr()
                .build();


        final PriceInfo mergedPriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.VALID_FROM_DEACTIVATED_SC2_TPR4)
                .validTo(PriceValues.VALID_TO)
                .amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY))
                .lastUpdated(lastUpdated)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo1, vkp0PriceInfo2);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo1);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vkp0PriceInfo1, vka0PriceInfo1, mergedPriceInfo1);


        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(lastUpdated,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(lastUpdated, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildSingleVka0PriceForTprWithWasPrice() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .isTpr()
                .validTo(PriceValues.END_OF_2018)
                .buildForTprWithWasPrice();

        final List<PriceInfo> vkp0PriceInfoList = Collections.emptyList();
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }
}
