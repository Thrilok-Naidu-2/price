package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.domain.PriceEnums;

public class OrganisationPriceRetriever extends PriceRetriever {

    private PriceEnums.Level level = PriceEnums.Level.ORGANISATION;

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getOrganisationId(nodeId);
    }

    protected PriceEnums.Level getLevel() {
        return level;
    }

}
