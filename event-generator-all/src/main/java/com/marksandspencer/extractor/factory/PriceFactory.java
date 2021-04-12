package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.event.Price;

public class PriceFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";


    public static Price getDefaultPrice() {
        return PriceFactory.getPrice(DEFAULT_PRODUCT_ID);
    }


    private static Price getPrice(final String productId) {
        final Price price = new Price();
        price.setProductId(productId);
        return price;
    }


}