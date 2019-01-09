package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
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

    public RetailPrice getPrice(final String productId, final String nodeId, final String gln) {
        final RetailPrice price = repository.findByProductIdAndNodeId(productId, nodeId);
        RetailPrice filteredPrice = null;
        if (isAvailablePrice(price)) {
            filteredPrice = priceHelper.filterPriceByNodeId(price, nodeId);
        } else if (shouldGetParentHierarchyPrices) {
            filteredPrice = getParentHierarchyLevelPrice(productId, nodeId, gln);
        }
        return filteredPrice;
    }

    public List<RetailPrice> getPrices(final List<String> productIds, final String nodeId, final String gln) {
        final List<RetailPrice> priceList = repository.findByProductIdInAndNodeId(productIds, nodeId);
        final List<RetailPrice> filteredPriceList = priceHelper.filterPricesByNodeId(priceList, nodeId);
        if (!CommonUtils.areListsWithEqualSize(productIds, filteredPriceList) && shouldGetParentHierarchyPrices) {
            final List<RetailPrice> parentHierarchyPrices = getParentHierarchyPricesForProductIdsWithoutPrice(productIds, nodeId, filteredPriceList, gln);
            filteredPriceList.addAll(parentHierarchyPrices);
        }
        return filteredPriceList;
    }

    protected abstract String getMappedNodeId(final String nodeId);

    protected abstract PriceEnums.Level getLevel();

    private PriceRetriever getParentHierarchyLevelPriceRetriever() {
        final PriceEnums.Level level = getLevel();
        return priceRetrieverFactory.getParentLevelPriceRetriever(level);
    }

    private RetailPrice getParentHierarchyLevelPrice(final String productId, final String nodeId, final String gln) {
        RetailPrice price = null;
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        if (parentHierarchyPriceRetriever != null) {
            final String mappedNodeId = parentHierarchyPriceRetriever.getMappedNodeId(gln);
            price = parentHierarchyPriceRetriever.getPrice(productId, mappedNodeId, gln);
        }
        return price;
    }

    private List<RetailPrice> getParentHierarchyPricesForProductIdsWithoutPrice(final List productIds, final String nodeId, final List<RetailPrice> priceList, final String gln) {
        final List<String> productIdsWithPrices = priceList.stream().map(price -> price.getProductId()).collect(Collectors.toList());
        final List<String> productIdsWithoutPrices = CommonUtils.filterElementsFromList(productIds, productIdsWithPrices);
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        List<RetailPrice> parentHierarchyPriceList = new ArrayList<>();
        if (parentHierarchyPriceRetriever != null) {
            final String mappedNodeId = parentHierarchyPriceRetriever.getMappedNodeId(gln);
            parentHierarchyPriceList = parentHierarchyPriceRetriever.getPrices(productIdsWithoutPrices, mappedNodeId, gln);
        }
        return parentHierarchyPriceList;
    }

    private boolean isAvailablePrice(final Price price) {
        return price != null;
    }

    // wholesale price code

    public WholesalePrice getWholesalePrice(final String productId, final String nodeId) {
        final WholesalePrice wholesalePrice = wholesalePriceRepository.findByProductIdAndNodeId(productId, nodeId);
        WholesalePrice filteredPrice = null;
        if (isAvailablePrice(wholesalePrice)) {
            // wholesalePrice  is being passed as method argument and it gets updated in the method and the same object is used as return param
            filteredPrice = priceHelper.filterWholesalePriceByNodeId(wholesalePrice, nodeId);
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
