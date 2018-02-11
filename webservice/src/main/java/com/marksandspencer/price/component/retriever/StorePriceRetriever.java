package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.domain.PriceEnums;

public class StorePriceRetriever extends PriceRetriever {

    private PriceEnums.Level level = PriceEnums.Level.STORE;

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getSapSiteCode(nodeId);
    }

    protected PriceEnums.Level getLevel() {
        return level;
    }
}
