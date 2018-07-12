package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

public class PriceListPriceFactory extends AbstractPriceFactory {

    public static Price buildPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithOutOfSequence() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(PriceValues.LAST_UPDATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithMarkdown() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyForVka0(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder()
                        .isMarkdownPrice()
                        .validTo(PriceValues.END_OF_2018)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithMarkdownWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder()
                        .isMarkdownPrice()
                        .validTo(PriceValues.END_OF_2018)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildUnorderedOutOfDatePrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2018)
                        .validTo(PriceValues.END_OF_2018)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2017)
                        .validTo(PriceValues.END_OF_2017)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildUnorderedPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2018)
                        .validTo(PriceValues.END_OF_2018)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2017)
                        .validTo(PriceValues.END_OF_2017)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildOrderedPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2017)
                        .validTo(PriceValues.END_OF_2017)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2018)
                        .validTo(PriceValues.END_OF_2018)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithCurrentAndFutureDatedRecords() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithCurrentAndFutureDates();

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithCurrentAndFutureDatedRecordsWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithCurrentAndFutureDatesWithoutMergedPriceInfo();

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithPastAndFutureDates() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST, PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                new PriceInfoBuilder()
                    .validTo(PriceValues.END_OF_2018)
                    .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                    .messageId(PriceValues.MESSAGE_ID_2019)
                    .build(),
                new PriceInfoBuilder()
                    .validFrom(PriceValues.START_OF_2019)
                    .validTo(PriceValues.END_OF_2019)
                    .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                    .messageId(PriceValues.MESSAGE_ID_2019)
                    .build(),
                new PriceInfoBuilder()
                    .validFrom(PriceValues.START_OF_2020)
                    .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                    .messageId(PriceValues.MESSAGE_ID_2019)
                    .build()
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildWholesalePrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }



}
