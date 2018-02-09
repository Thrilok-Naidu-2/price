package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import org.springframework.beans.factory.annotation.Autowired;

public class StorePriceRetriever extends PriceRetriever {

    @Autowired
    private PriceHelper priceHelper;

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getSapSiteCode(nodeId);
    }

    protected PriceRetriever getParentHierarchyLevelPriceRetriever() {
        return new PriceListPriceRetriever();
    }

}
