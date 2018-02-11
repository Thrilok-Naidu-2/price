package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.domain.PriceEnums;

public class PriceListPriceRetriever extends PriceRetriever {

    private PriceEnums.Level level = PriceEnums.Level.PRICELIST;

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getPriceListId(nodeId);
    }

    protected PriceEnums.Level getLevel() {
        return level;
    }

}
