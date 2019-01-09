package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;
import com.marksandspencer.price.utility.CommonUtils;

import java.util.List;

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

    public String getMappedGln(final String sapSiteCode) {
        return priceHelper.getGln(sapSiteCode);
    }


    protected PriceEnums.Level getLevel() {
        return level;
    }

    public RetailPrice getPrice(final String productId, final String nodeId, final String glnumber) {
        final String gln = CommonUtils.isSapSiteCode(nodeId) ? getMappedGln(nodeId) : nodeId;
        return super.getPrice(productId, gln, glnumber);
    }

    public List<RetailPrice> getPrices(final List<String> productIds, final String nodeId, final String glnumber) {
        final String gln = CommonUtils.isSapSiteCode(nodeId) ? getMappedGln(nodeId) : nodeId;
        return super.getPrices(productIds, gln, gln);
    }
}
