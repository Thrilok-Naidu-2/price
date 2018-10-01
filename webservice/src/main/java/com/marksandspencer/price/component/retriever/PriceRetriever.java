package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.utility.CommonUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public abstract class PriceRetriever {

    protected PriceRepository repository;

    protected WholesalePriceRepository wholesalePriceRepository;

    protected PriceListFilterByDateRepository priceListFilterByDateRepo;

    protected PriceHelper priceHelper;

    protected PriceRetrieverFactory priceRetrieverFactory;

    protected boolean shouldGetParentHierarchyPrices;

    public RetailPrice getPrice(final String productId, final String nodeId) {
       // final String mappedNodeId = CommonUtils.isSapSiteCode(nodeId) ? nodeId : requiresMappedNodeId() ? getMappedNodeId(nodeId) : nodeId;
        final String mappedNodeId = CommonUtils.isSapSiteCode(nodeId) ? (requiresMappedGln() ? getMappedGln(nodeId) : nodeId) : nodeId;
        final RetailPrice price = repository.findByProductIdAndNodeId(productId, mappedNodeId);
        RetailPrice filteredPrice = null;
        if (isAvailablePrice(price)) {
            filteredPrice = priceHelper.filterPriceByNodeId(price, mappedNodeId);
        } else if (shouldGetParentHierarchyPrices) {
            boolean isSapSiteCode = null != nodeId && !Constant.ORGANISATION_ID_DEFAULT.equals(nodeId) && nodeId.length() == 4;
            String gln = isSapSiteCode ? getMappedGln(nodeId) : nodeId;
            filteredPrice = getParentHierarchyLevelPrice(productId, gln);
        }
        return filteredPrice;
    }

    public List<RetailPrice> getPrices(final List<String> productIds, final String nodeId) {
//        final String mappedNodeId = CommonUtils.isSapSiteCode(nodeId) ? nodeId : requiresMappedNodeId() ? getMappedNodeId(nodeId) : nodeId;
        final String mappedNodeId = CommonUtils.isSapSiteCode(nodeId) ? (requiresMappedGln() ? getMappedGln(nodeId) : nodeId) : nodeId;
        final List<RetailPrice> priceList = repository.findByProductIdInAndNodeId(productIds, mappedNodeId);
        final List<RetailPrice> filteredPriceList = priceHelper.filterPricesByNodeId(priceList, mappedNodeId);
        if (!CommonUtils.areListsWithEqualSize(productIds, filteredPriceList) && shouldGetParentHierarchyPrices) {
            final List<RetailPrice> parentHierarchyPrices = getParentHierarchyPricesForProductIdsWithoutPrice(productIds, nodeId, filteredPriceList);
            filteredPriceList.addAll(parentHierarchyPrices);
        }
        return filteredPriceList;
    }

    protected abstract boolean requiresMappedNodeId();

    protected abstract boolean requiresMappedGln();

    protected abstract String getMappedNodeId(final String nodeId);

    public String getMappedSiteCode(final String nodeId) {
        return getMappedNodeId(nodeId);
    }

    public abstract String getMappedGln(final String sapSiteCode);

    protected abstract PriceEnums.Level getLevel();

    private PriceRetriever getParentHierarchyLevelPriceRetriever() {
        final PriceEnums.Level level = getLevel();
        return priceRetrieverFactory.getParentLevelPriceRetriever(level);
    }

    private RetailPrice getParentHierarchyLevelPrice(final String productId, final String nodeId) {
        RetailPrice price = null;
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        if (parentHierarchyPriceRetriever != null) {
            final String mappedNodeId = parentHierarchyPriceRetriever.getMappedNodeId(nodeId);
            price = parentHierarchyPriceRetriever.getPrice(productId, mappedNodeId);
        }
        return price;
    }

    private List<RetailPrice> getParentHierarchyPricesForProductIdsWithoutPrice(final List productIds, final String nodeId, final List<RetailPrice> priceList) {
        final List<String> productIdsWithPrices = priceList.stream().map(price -> price.getProductId()).collect(Collectors.toList());
        final List<String> productIdsWithoutPrices = CommonUtils.filterElementsFromList(productIds, productIdsWithPrices);
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        List<RetailPrice> parentHierarchyPriceList = new ArrayList<>();
        if (parentHierarchyPriceRetriever != null) {
            final String mappedNodeId = parentHierarchyPriceRetriever.getMappedNodeId(nodeId);
            parentHierarchyPriceList = parentHierarchyPriceRetriever.getPrices(productIdsWithoutPrices, mappedNodeId);
        }
        return parentHierarchyPriceList;
    }

    private boolean isAvailablePrice(final Price price) {
        return price != null;
    }

    // wholesale price code

    public WholesalePrice getWholesalePrice(final String productId, final String nodeId) {
        final String mappedNodeId = requiresMappedNodeId() ? getMappedNodeId(nodeId) : nodeId;
        final WholesalePrice wholesalePrice = wholesalePriceRepository.findByProductIdAndNodeId(productId, mappedNodeId);
        WholesalePrice filteredPrice = null;
        if (isAvailablePrice(wholesalePrice)) {
            filteredPrice = priceHelper.filterWholesalePriceByNodeId(wholesalePrice, mappedNodeId);
        }
        /* There's currently no need to go up a level for wholesale.
		else if (shouldGetParentHierarchyPrices) {
            filteredPrice = getParentHierarchyLevelPriceForWholeSalePrice(productId, nodeId);
        }*/
        return wholesalePrice;
    }


    // new endpoint for Price listing by validfrom date

    public Page<PriceListingByStartDate> getPricesByStartDate(final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        final Page<PriceListingByStartDate> priceList = priceListFilterByDateRepo.findBynodeIdInAndStartDate(nodeId, startDate, endDate, pageable);
        return priceList;
    }
}
