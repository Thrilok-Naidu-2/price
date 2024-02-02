package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;

public class PriceReconciliationDataFactory {

    private PriceReconciliationDataFactory () {}

    public static PriceReconciliationData createReconciliationData(String messageId) {
        PriceReconciliationData priceReconciliationData = new PriceReconciliationData();
        priceReconciliationData.setIdocNumber(messageId);
        priceReconciliationData.setMessageId("807877a855cd11e9a8ea00001a7619ba");
        return priceReconciliationData;
    }
}
