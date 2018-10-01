package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;

public class OrganisationPriceRetriever extends PriceRetriever {

    private PriceEnums.Level level = PriceEnums.Level.ORGANISATION;

    private static boolean REQUIRES_MAPPED_NODE_ID = false;

    private static boolean REQUIRES_MAPPED_GLN = false;

    public OrganisationPriceRetriever(final PriceRepository repository, final  WholesalePriceRepository wholesalePriceRepository, final PriceHelper priceHelper,
                                      final PriceRetrieverFactory priceRetrieverFactory, final boolean shouldGetParentHierarchyPrices, final PriceListFilterByDateRepository priceListFilterByDateRepo) {
        this.repository = repository;
        this.wholesalePriceRepository = wholesalePriceRepository;
        this.priceHelper = priceHelper;
        this.priceRetrieverFactory = priceRetrieverFactory;
        this.shouldGetParentHierarchyPrices = shouldGetParentHierarchyPrices;
        this.priceListFilterByDateRepo = priceListFilterByDateRepo;
    }

    protected boolean requiresMappedNodeId() {
        return REQUIRES_MAPPED_NODE_ID;
    }

    protected boolean requiresMappedGln() {
        return REQUIRES_MAPPED_GLN;
    }

    protected String getMappedNodeId(final String nodeId) {
        return priceHelper.getOrganisationId(nodeId);
    }

    public String getMappedGln(final String sapSiteCode) {
        return priceHelper.getGln(sapSiteCode);
    }

    protected PriceEnums.Level getLevel() {
        return level;
    }

}
