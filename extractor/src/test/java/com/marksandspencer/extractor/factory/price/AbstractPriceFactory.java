package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;

import java.time.Instant;
import java.util.Arrays;

public abstract class AbstractPriceFactory {

    protected static PriceInfoBuilder PRICE_INFO_FULL_PRICE = new PriceInfoBuilder();

    protected static PriceInfoBuilder PRICE_INFO_MARKDOWN = new PriceInfoBuilder().isMarkdownPrice();

    protected static Price buildPrice(final Instant createdTimestamp, final String productId, final PriceHierarchy... priceHierarchies) {
        final Price price = new Price();
        price.setCreatedTimeStamp(createdTimestamp);
        price.setProductId(productId);
        price.setPriceHierarchies(Arrays.asList(priceHierarchies));

        return price;
    }



}
