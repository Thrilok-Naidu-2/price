package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

public class StorePriceFactory extends AbstractPriceFactory {

    private static final PriceInfo STORE_PRICE_INFO = new PriceInfoBuilder().isStorePrice().build();

    public static final String AVERAGE_AMOUNT = PriceValues.AVERAGE_AMOUNT;

    public static Price buildPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().isStorePrice().isTpr().idocNumber(null).build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithoutMergedPriceInfo() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchyWithoutMergedPriceInfo(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().isStorePrice().isTpr().buildForTpr());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildPriceWithAverageAmount() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchyWithoutMergedPriceInfo(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().averageAmount(AVERAGE_AMOUNT).isStorePrice().isTpr().buildForTpr());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1, priceHierarchy);
    }

    public static Price buildMulticurrencyPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyStorePriceHierarchyWithVkA0(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                new PriceInfoBuilder().isStorePrice().promotion(PriceValues.PROMOTION).idocNumber(null).build(),
                new PriceInfoBuilder().isStorePrice().promotion(PriceValues.PROMOTION).isMulticurrencyPrice().idocNumber(null).build()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

    public static Price buildTprPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildTprStorePrice(PriceValues.STORE_ID, PriceValues.GLN, PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                new PriceInfoBuilder().isStorePrice().promotion(PriceValues.PROMOTION).promotionDescription(PriceValues.PROMOTION_DESC)
                        .tprType(PriceEnumUtil.parseTprType(PriceValues.TPR_TYPE)).tprDescription(PriceEnumUtil.parseTprDescription(PriceValues.TPR_DESC)).idocNumber(null).buildForTpr()
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

}
