package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;

public class StorePriceRetriever extends PriceRetriever {

    private PriceEnums.Level level = PriceEnums.Level.STORE;

    public StorePriceRetriever(final PriceRepository repository, final WholesalePriceRepository wholesalePriceRepository,
                               final PriceHelper priceHelper, final PriceRetrieverFactory priceRetrieverFactory, final boolean shouldGetParentHierarchyPrices, final PriceListFilterByDateRepository priceListFilterByDateRepo) {
        this.repository = repository;
        this.wholesalePriceRepository = wholesalePriceRepository;
        this.priceHelper = priceHelper;
        this.priceRetrieverFactory = priceRetrieverFactory;
        this.shouldGetParentHierarchyPrices = shouldGetParentHierarchyPrices;
        this.priceListFilterByDateRepo = priceListFilterByDateRepo;
    }

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getSapSiteCode(nodeId);
    }

    protected PriceEnums.Level getLevel() {
        return level;
    }
}
