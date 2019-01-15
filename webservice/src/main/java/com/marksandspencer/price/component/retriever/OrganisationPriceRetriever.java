package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;
import com.marksandspencer.price.utility.CommonUtils;

public class OrganisationPriceRetriever extends PriceRetriever {

    private PriceEnums.Level level = PriceEnums.Level.ORGANISATION;

    public OrganisationPriceRetriever(final PriceRepository repository, final  WholesalePriceRepository wholesalePriceRepository, final PriceHelper priceHelper,
                                      final PriceRetrieverFactory priceRetrieverFactory, final boolean shouldGetParentHierarchyPrices, final PriceListFilterByDateRepository priceListFilterByDateRepo) {
        this.repository = repository;
        this.wholesalePriceRepository = wholesalePriceRepository;
        this.priceHelper = priceHelper;
        this.priceRetrieverFactory = priceRetrieverFactory;
        this.shouldGetParentHierarchyPrices = shouldGetParentHierarchyPrices;
        this.priceListFilterByDateRepo = priceListFilterByDateRepo;
    }

    protected String getMappedNodeId(final String nodeId) {
        if (CommonUtils.isOrganisation(nodeId)) {
            return nodeId;
        }
        return CommonUtils.isPriceList(nodeId) ? priceHelper.getOrganisationIdFromPriceList(nodeId) : priceHelper.getOrganisationIdFromGln(nodeId);
    }

    protected String getGlnFromLocationId(final String locationId) {
        return locationId;
    }

    protected PriceEnums.Level getLevel() {
        return level;
    }

}
