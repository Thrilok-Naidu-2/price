package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import org.springframework.beans.factory.annotation.Autowired;

public class PriceListPriceRetriever extends PriceRetriever {

    @Autowired
    private PriceHelper priceHelper;

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getPriceListId(nodeId);
    }

    protected PriceRetriever getParentHierarchyLevelPriceRetriever() {
        return new OrganisationPriceRetriever();
    }

}
