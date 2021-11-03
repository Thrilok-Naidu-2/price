package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;

import java.time.Instant;
import java.util.Arrays;

public abstract class AbstractPriceFactory {

    protected static PriceInfoBuilder PRICE_INFO_FULL_PRICE = new PriceInfoBuilder();

    protected static PriceInfoBuilder PRICE_INFO_TPR = new PriceInfoBuilder().isTpr();

    protected static Price buildPrice(final Instant createdTimestamp, final String productId, final String nodeId, final PriceHierarchy... priceHierarchies) {
        final Price price = new Price();
        price.setCreatedTimeStamp(createdTimestamp);
        price.setProductId(productId);
        price.setPriceHierarchies(Arrays.asList(priceHierarchies));
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setLastUpdatedNodeId(nodeId);
        return price;
    }



}
