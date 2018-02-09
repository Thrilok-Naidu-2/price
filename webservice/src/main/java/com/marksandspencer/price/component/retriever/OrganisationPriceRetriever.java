package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.configuration.Constant;

public class OrganisationPriceRetriever extends PriceRetriever {

    protected String getMappedNodeId(final String nodeId) {
        return Constant.ORGANISATION_ID_DEFAULT;
    }

    protected PriceRetriever getParentHierarchyLevelPriceRetriever() {
        throw new RuntimeException("No parent hierarchy level price retriever available for Organisation");
    }

}
