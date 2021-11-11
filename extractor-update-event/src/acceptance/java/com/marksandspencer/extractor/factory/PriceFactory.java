package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.AdminPrice;
import com.marksandspencer.extractor.domain.persistence.Price;

import java.time.Instant;


public class PriceFactory {

    private static final String LABELTYPE = "J";

    private static final String NODE_NA = "NA";


    public static Price createPriceWithAdmin(final String productId) {

        final Price price = new Price();
        price.setLastUpdatedNodeId(NODE_NA);
        price.setProductId(productId);
        AdminPrice adminPrice = new AdminPrice();
        adminPrice.setLabelType(LABELTYPE);
        adminPrice.setLastUpdatedTimeStamp(Instant.now());
        price.setAdminPrice(adminPrice);
        return price;
    }

    public static Price createPriceWithoutAdmin(String productId) {
        final Price price = new Price();
        price.setProductId(productId);
        return price;
    }
}
