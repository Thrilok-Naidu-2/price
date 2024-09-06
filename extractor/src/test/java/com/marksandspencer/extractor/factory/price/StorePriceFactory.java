package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

import java.time.Instant;
import java.util.Arrays;

public class StorePriceFactory extends AbstractPriceFactory {

    private static final PriceInfo STORE_PRICE_INFO = new PriceInfoBuilder().isStorePrice().build();

    public static final String AVERAGE_AMOUNT = PriceValues.AVERAGE_AMOUNT;

    private static final PriceEnums.AssortmentListType FOODS = PriceEnums.AssortmentListType.Foods;

    public static Price buildPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().isStorePrice().isTpr().idocNumber(null).build());
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithDeactivatedTpr() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchyWithDeactivatedTpr(PriceValues.STORE_ID, PriceValues.GLN,
                PriceValues.CREATED_TIMESTAMP_START_OF_2018, Arrays.asList(new PriceInfoBuilder().isStorePrice().isTpr().idocNumber(null).build()),
                Arrays.asList(new PriceInfoBuilder().buildForStoreDeactivatedTpr(PriceValues.PROMOTION_2)));
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchyWithoutMergedPriceInfo(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().isStorePrice().isTpr().buildForTpr());
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfoWithDeactTpr() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchyNoMergedPriceInfoWithDeactTpr(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, Arrays.asList(new PriceInfoBuilder().isStorePrice()
                .isTpr().buildForTpr()), Arrays.asList(new PriceInfoBuilder().isStorePrice().isTpr().conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0).conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0).markdownIndicator(false)
                .promotionDeactivationIndicator(PriceValues.PROMOTION_DEACTIVATION_IND).buildForStoreDeactivatedTpr(PriceValues.PROMOTION)));
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfoDeactTprWithAllFields() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchyNoMergedPriceInfoWithDeactTpr(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, Arrays.asList(new PriceInfoBuilder().isStorePrice()
                .isTpr().buildForTpr()), Arrays.asList(new PriceInfoBuilder().isStorePrice().isTpr().conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0).conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0).markdownIndicator(false)
                .promotionDeactivationIndicator(PriceValues.PROMOTION_DEACTIVATION_IND).buildForStoreDeactivatedTprWithAllFields(PriceValues.PROMOTION)));
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithAverageAmount() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchyWithoutMergedPriceInfo(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().averageAmount(AVERAGE_AMOUNT).isStorePrice().isTpr().buildForTpr());
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1, priceHierarchy);
    }

    public static Price buildMulticurrencyPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyStorePriceHierarchyWithVkA0(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                new PriceInfoBuilder().isStorePrice().promotion(PriceValues.PROMOTION).idocNumber(null).build(),
                new PriceInfoBuilder().isStorePrice().promotion(PriceValues.PROMOTION).isMulticurrencyPrice().idocNumber(null).build()
        );
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildTprPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildTprStorePrice(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder().isStorePrice().promotion(PriceValues.PROMOTION).promotionDescription(PriceValues.PROMOTION_DESC)
                        .tprType(PriceValues.TPR_TYPE).tprDescription(PriceValues.TPR_DESC).idocNumber(null).buildForTpr()
        );
        return buildPriceForStore(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    private static Price buildPriceForStore(final Instant createdTimestamp, final String productId, final PriceHierarchy... priceHierarchies) {
        final Price price = new Price();
        price.setCreatedTimeStamp(createdTimestamp);
        price.setProductId(productId);
        price.setAssortmentListType(FOODS);
        price.setPriceHierarchies(Arrays.asList(priceHierarchies));
        price.setLastUpdatedNodeId(PriceValues.GLN);
        return price;
    }

}
