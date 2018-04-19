package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

public class StorePriceFactory extends AbstractPriceFactory {

    public static Price buildPrice() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(PriceValues.STORE_ID, new PriceInfoBuilder().isMarkdownPrice().messageId(PriceValues.MESSAGE_ID_STORE).build());
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER, priceHierarchy);
    }

}
