package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public class PriceListPriceFactory extends AbstractPriceFactory {

    public static Price buildPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWithOutOfSequence() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(PriceValues.LAST_UPDATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWithTpr() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyForVka0(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder()
                        .isTpr()
                        .validTo(PriceValues.END_OF_2018)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWithTprWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder()
                        .isTpr()
                        .validTo(PriceValues.END_OF_2018)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWithTDeactivatedTpr() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierWithDeactTprAndNoMerged(PriceValues.CREATED_TIMESTAMP_START_OF_2018,

                Arrays.asList(new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .build()),
                Arrays.asList(new PriceInfoBuilder()
                        .isTpr()
                        .validFrom(PriceValues.START_OF_2019)
                        .validTo(PriceValues.END_OF_2019)
                        .promotionDeactivationIndicator(PriceValues.PROMOTION_DEACTIVATION_IND)
                        .buildForDeactivatedTpr())
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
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
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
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
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildOrderedPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2017, PriceValues.END_OF_2017),
                PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2018, PriceValues.START_OF_2018),
                PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2019, PriceValues.END_OF_TIME)
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildContiguousPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2017, PriceValues.END_OF_2017),
                PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2018, PriceValues.END_OF_2018),
                PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2019, PriceValues.END_OF_TIME)
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWithCurrentAndFutureDatedRecords() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithCurrentAndFutureDates();

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildPriceWithCurrentAndFutureDatedRecordsWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchyWithCurrentAndFutureDatesWithoutMergedPriceInfo();

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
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

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildWholesalePrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, priceHierarchy);
    }

    public static Price buildPriceSameAsExisting() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2019, new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                .idocNumber(PriceValues.IDOC_NUMBER_0000001688445940).build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, priceHierarchy);
    }

    public static Price buildNonContiguousPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildNonContiguousPriceHierarchy();
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildOverlappingPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildOverlappingPrice();
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }

    public static Price buildWholesalePriceWithMultipleArticles() {
        final PriceHierarchy priceHierarchy1 = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2017,
                new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                        .idocNumber(PriceValues.IDOC_NUMBER_0000001688445940).messageId(PriceValues.MESSAGE_ID_2019).build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER_WHOLESALE, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, priceHierarchy1);

    }

    public static Price buildLatestWholesalePriceWithMultipleArticles() {
        final PriceHierarchy priceHierarchy1 = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                        .idocNumber(PriceValues.IDOC_NUMBER_0000001688445940).build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER_WHOLESALE, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, priceHierarchy1);

    }

    public static Price buildLatestWholesalePrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                        .idocNumber(PriceValues.IDOC_NUMBER_0000001688445940).build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, priceHierarchy);
    }

    public static Price buildWholesalePriceWithMultipleNodes() {
        final PriceHierarchy priceHierarchy1 = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE_41, PriceValues.CREATED_TIMESTAMP_START_OF_2017, new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017).build());
        final PriceHierarchy priceHierarchy2 = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, priceHierarchy1, priceHierarchy2);

    }

    public static Price buildLatestWholesalePriceWithMultipleNodes() {
        final PriceHierarchy priceHierarchy1 = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2019, new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019).build());
        final PriceHierarchy priceHierarchy2 = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE_41, PriceValues.CREATED_TIMESTAMP_START_OF_2019, new PriceInfoBuilder().lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019).build());

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2019, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE_41, priceHierarchy1, priceHierarchy2);

    }

    public static Price buildWholesalePriceWithVka0() {
        final PriceInfo vka0PriceInfo = new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2017)
                .idocNumber(PriceValues.IDOC_NUMBER_0000001688445940)
                .isTpr()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018).build();

        final PriceInfo vkp0PriceInfo = new PriceInfoBuilder()
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .validFrom(PriceValues.START_OF_2018)
                .build();

        final PriceInfo mergedVkp0PriceInfo = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018)
                .build();

        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo);
        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo);
        final List<PriceInfo> mergedPriceInfoList = Arrays.asList(vka0PriceInfo, mergedVkp0PriceInfo);

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                mergedPriceInfoList
        );

        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, priceHierarchy);
    }

    public static ReconciliationData buildReconciliationData(String messageId, String idocNumber, Instant lastUpdated) {
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        reconciliationData.setMessageId(messageId);
        return reconciliationData;
    }

    public static Price buildOosBrandNewProduct() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2017, new PriceInfoBuilder().build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2017, PriceValues.ARTICLE_NUMBER1, PriceValues.NODE_ID_PRICE_LIST, priceHierarchy);
    }



}
