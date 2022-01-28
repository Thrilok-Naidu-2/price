package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.FuturePriceListingByStartDate;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.exception.NoPriceFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public RetailPrice getPrice(final String productId, final String locationId) {
        final String gln = getGlnFromLocationId(locationId);
        final String nodeId = getMappedNodeId(gln);
        final RetailPrice price = repository.findByProductIdAndNodeId(productId, nodeId);
        RetailPrice filteredPrice = null;
        if (isAvailablePrice(price, nodeId)) {
            filteredPrice = priceHelper.filterPriceByNodeId(price, nodeId);
        } else if (shouldGetParentHierarchyPrices) {
            logger.info("Traversing up the hierarchy to get the price");
            filteredPrice = getParentHierarchyLevelPrice(productId, gln);
        }
        return filteredPrice;
    }

    public List<RetailPrice> getPrices(final List<String> productIds, final String locationId) {

        final String gln = getGlnFromLocationId(locationId);
        final String nodeId = getMappedNodeId(gln);
        final List<RetailPrice> priceList = repository.findByProductIdInAndNodeId(productIds, nodeId);
        final List<RetailPrice> filteredPriceList = priceHelper.filterPricesByNodeId(priceList, nodeId);

        if (!CommonUtils.areListsWithEqualSize(productIds, filteredPriceList) && shouldGetParentHierarchyPrices) {
            final List<RetailPrice> parentHierarchyPrices = getParentHierarchyPricesForProductIdsWithoutPrice(productIds, filteredPriceList, gln);
            filteredPriceList.addAll(parentHierarchyPrices);
        }
        return filteredPriceList;
    }

    protected abstract String getMappedNodeId(final String gln);

    protected abstract PriceEnums.Level getLevel();

    private PriceRetriever getParentHierarchyLevelPriceRetriever() {
        final PriceEnums.Level level = getLevel();
        return priceRetrieverFactory.getParentLevelPriceRetriever(level);
    }

    private RetailPrice getParentHierarchyLevelPrice(final String productId, final String locationId) {
        RetailPrice price = null;
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        if (parentHierarchyPriceRetriever != null) {
            price = parentHierarchyPriceRetriever.getPrice(productId, locationId);
        }
        return price;
    }

    private List<RetailPrice> getParentHierarchyPricesForProductIdsWithoutPrice(final List<String> productIds, final List<RetailPrice> priceList, final String gln) {
        final List<String> productIdsWithPrices = priceList.stream().map(Price::getProductId).collect(Collectors.toList());
        final List<String> productIdsWithoutPrices = CommonUtils.filterElementsFromList(productIds, productIdsWithPrices);
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        List<RetailPrice> parentHierarchyPriceList = new ArrayList<>();
        if (parentHierarchyPriceRetriever != null) {
            parentHierarchyPriceList = parentHierarchyPriceRetriever.getPrices(productIdsWithoutPrices, gln);
        }
        return parentHierarchyPriceList;
    }

    protected String getGlnFromLocationId(final String locationId) {
        return CommonUtils.isSapSiteCode(locationId) ? priceHelper.getGln(locationId) : locationId;
    }

    private boolean isAvailablePrice(final Price price, String nodeId) {
        boolean isPriceAvailable = false;
        if (price != null) {
            List<PriceHierarchy> filteredHierarchies = price.getPriceHierarchies().stream().filter(priceHierarchy -> priceHierarchy.getNodeId().equals(nodeId)).collect(Collectors.toList());
            final List<PriceByUnitOfPrice> filteredUnitOfPriceList = filteredHierarchies.get(0).getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
            if (filteredUnitOfPriceList.size() > 1) {
                logger.error("More than one active unit of price found");
                throw new RuntimeException("Internal Server Error");
            } else if (!filteredUnitOfPriceList.isEmpty()) {
                final List<PriceByCurrency> filteredPriceByCurrency = filteredUnitOfPriceList.get(0).getPriceByCurrency().stream().filter(priceByCurrency -> !priceByCurrency.getPriceInfoList().isEmpty()).collect(Collectors.toList());
                if (filteredPriceByCurrency.isEmpty()) {
                    logger.info("priceInfoList is empty");
                } else {
                    isPriceAvailable = true;
                }

            }
        }
        logger.info("isPriceAvailable" + isPriceAvailable);
        return isPriceAvailable;
    }

    // wholesale price code

    public WholesalePrice getWholesalePrice(final String productId, final String nodeId) {
        final WholesalePrice wholesalePrice = wholesalePriceRepository.findByProductIdAndNodeId(productId, nodeId);
        WholesalePrice filteredPrice = null;
        if (isAvailablePrice(wholesalePrice, nodeId)) {
            // wholesalePrice  is being passed as method argument and it gets updated in the method and the same object is used as return param
            filteredPrice = priceHelper.filterWholesalePriceByNodeId(wholesalePrice, nodeId);
        } else {
            throw new NoPriceFoundException("Price could not be found for product ID: " + productId + " and node ID: " + nodeId);

        }
        /* There's currently no need to go up a level for wholesale.
		else if (shouldGetParentHierarchyPrices) {
            filteredPrice = getParentHierarchyLevelPriceForWholeSalePrice(productId, nodeId);
        }*/
        return wholesalePrice;
    }

    public List<WholesalePrice> getWholesalePrices(final List<String> productIds, final String nodeId) {
        final List<WholesalePrice> wholesalePriceList = wholesalePriceRepository.findByProductIdsAndNodeId(productIds, nodeId);
        final List<WholesalePrice> filteredWholesalePriceList = priceHelper.filterWholesalePricesByNodeId(wholesalePriceList, nodeId);
        return filteredWholesalePriceList;
    }


    // new endpoint for Price listing by validfrom date

    public Page<PriceListingByStartDate> getPricesByStartDate(final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        final Page<PriceListingByStartDate> priceList = priceListFilterByDateRepo.findByNodeIdInAndStartDate(nodeId, startDate, endDate, pageable);
        return priceList;
    }

    public Page<FuturePriceListingByStartDate> getFuturePriceByStartDate(final PriceEnums.AssortmentListTypeTarget assortmentListType, final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        final Page<FuturePriceListingByStartDate> priceList = priceListFilterByDateRepo.findByFuturePrice(assortmentListType, nodeId, startDate, endDate, pageable);
        return priceList;
    }
}
