package com.marksandspencer.extractor.domain.kafka;

public interface PriceConditionValue {

    String getCurrencyKey();

    String getAmount();

    String getQuantity();

    String getFoodsLastRetailPrice();

}
