package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;

public class StorePriceRetriever extends PriceRetriever {

    private PriceEnums.Level level = PriceEnums.Level.STORE;

    public StorePriceRetriever(final PriceRepository repository, final PriceHelper priceHelper, final PriceRetrieverFactory priceRetrieverFactory) {
        this.repository = repository;
        this.priceHelper = priceHelper;
        this.priceRetrieverFactory = priceRetrieverFactory;
    }

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getSapSiteCode(nodeId);
    }

    protected PriceEnums.Level getLevel() {
        return level;
    }
}
