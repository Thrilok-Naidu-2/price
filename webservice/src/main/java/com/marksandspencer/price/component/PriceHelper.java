package com.marksandspencer.price.component;

import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.utility.DateUtility;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceHelper {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final PriceRepository priceRepository;

	private final CacheLoader cacheLoader;

	public PriceHelper(PriceRepository priceRepository, CacheLoader cacheLoader) {
		this.priceRepository = priceRepository;
		this.cacheLoader = cacheLoader;
	}

	public List<String> getProductIdsNotInPriceList(final List<String> productIds, final List<RetailPrice> prices) {
		final List<String> existingPriceIds = prices.stream().map(price -> price.getProductId()).collect(Collectors.toList());
		return getElementsNotInList(productIds, existingPriceIds);
	}

	private List<String> getElementsNotInList(final List<String> elements, final List<String> filter) {
		return elements.stream().filter(element -> !filter.contains(element)).collect(Collectors.toList());
	}

	public  RetailPrice getPriceListPrice(final String productId, final String nodeId) {
		RetailPrice price = priceRepository.findByProductIdAndNodeId(productId, nodeId);
		if (price == null) {
			throw new NoPriceFoundException("Price for product with id " + productId + " and nodeId " + nodeId + "was not found.");
		}
		RetailPrice priceFilteredByNodeId = filterPriceByNodeId(price, nodeId);
		return priceFilteredByNodeId;

	}

	public RetailPrice filterPriceByNodeId(final RetailPrice price, final String nodeId) {
		price.setPriceHierarchies(price.getPriceHierarchies().stream().filter(priceHierarchy -> nodeId.equals(priceHierarchy.getNodeId())).collect(Collectors.toList()));
		return price;
	}

	public List<RetailPrice> filterPricesByNodeId(final List<RetailPrice> priceList, final String nodeId) {
		return priceList == null ? Collections.emptyList() : priceList.stream().map(price -> filterPriceByNodeId(price, nodeId)).collect(Collectors.toList());
	}

	public String getOrganisationId(final String nodeId) {
		// currently only the default used in any case
		return Constant.ORGANISATION_ID_DEFAULT;
	}

	public String getPriceListId(String gln) {
		List<GlnToPriceListCache> cacheLoaderGlnToPriceListCacheList = cacheLoader.getGlnToPriceListCacheList();
		List<GlnToPriceListCache> filteredGlnToPriceListCache = cacheLoaderGlnToPriceListCacheList.stream().filter(glnToPriceList -> glnToPriceList.getId().equals(gln)).collect(Collectors.toList());
		if (filteredGlnToPriceListCache.isEmpty()) {
			throw new NoPriceFoundException("No PriceList Found for GLN" + gln);
		}
		return filteredGlnToPriceListCache.stream().findAny().get().getValue();
	}

	public String getSapSiteCode(String gln) {
		List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
		List<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache =  cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> glnToSapSiteCode.getId().equals(gln)).collect(Collectors.toList());
		if (filteredGlnToSapSiteCodeCache.isEmpty()) {
			throw new NoPriceFoundException("No Sap SiteCode Found for GLN" + gln);
		}
		return filteredGlnToSapSiteCodeCache.stream().findAny().get().getValue();
	}

	public List<RetailPrice> getPriceListPriceForProductsNotHavingStorePrice(List<RetailPrice> prices, List<String> productIds, String nodeId) {
		List<String> priceListProductId = getProductIdsNotInPriceList(productIds, prices);
		String priceListId = getPriceListId(nodeId);
		List<RetailPrice> pricelistPrice = priceRepository.findByProductIdInAndNodeId(priceListProductId, priceListId).stream().map(price -> filterPriceByNodeId(price, priceListId)).collect(Collectors.toList());
		return pricelistPrice;
	}

	public String getHierarchyType(final String nodeId) {
		String hierarchyType = null;
		if (nodeId.equalsIgnoreCase(Constant.MAINCHAIN_PRICELISTID)) {
			hierarchyType = Constant.MAINCHAIN;
		}  else if (nodeId.equalsIgnoreCase(Constant.OUTLET_PRICELISTID)) {
			hierarchyType = Constant.OUTLET;
		}
		if (hierarchyType == null) {
			throw new RuntimeException("No hierarchyType Found for nodeId" + nodeId);
		}
		return hierarchyType;
	}

	// wholesale price

	public WholesalePrice filterWholesalePriceByNodeId(final WholesalePrice wholesaleprice, final String nodeId) {
		wholesaleprice.setPriceHierarchies(wholesaleprice.getPriceHierarchies().stream().filter(priceHierarchy -> nodeId.equals(priceHierarchy.getNodeId())).collect(Collectors.toList()));
		return wholesaleprice;
	}

	// common code for service impl's

    public PriceHierarchy processPriceByUnitOfPriceList(PriceHierarchy priceHierarchy, final LocalDate startDate, final LocalDate endDate) {
        priceHierarchy.getPriceByUnitOfPriceList().forEach(priceByUnitOfPrice -> filterPriceByUnitOfPriceByDates(priceByUnitOfPrice, startDate, endDate));
        return priceHierarchy;
    }

    public PriceByUnitOfPrice filterPriceByUnitOfPriceByDates(final PriceByUnitOfPrice priceByUnitOfPrice, final LocalDate startDate, final LocalDate endDate) {
        final List<PriceByCurrency> priceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency();
        final List<PriceByCurrency> filteredPriceByCurrencyList = priceByCurrencyList.stream().map(priceByCurrency -> filterPriceByCurrencyByDates(priceByCurrency, startDate, endDate)).collect(Collectors.toList());
        priceByUnitOfPrice.setPriceByCurrency(filteredPriceByCurrencyList);
        return priceByUnitOfPrice;
    }

    public PriceByCurrency filterPriceByCurrencyByDates(final PriceByCurrency priceByCurrency, final LocalDate startDate, final LocalDate endDate) {
        final List<PriceInfo> priceInfoList = priceByCurrency.getPriceInfoList();
        final List<PriceInfo> filteredPriceInfoList = priceInfoList.stream().filter(priceInfo -> isPriceDatingValid(priceInfo, startDate, endDate)).collect(Collectors.toList());

        priceByCurrency.setPriceInfoList(filteredPriceInfoList);
        return priceByCurrency;
    }

    public boolean isPriceDatingValid(final PriceInfo priceInfo, LocalDate startDate, LocalDate endDate) {
        return isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate) || isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
    }

    public boolean isPriceInfoStartingAfterDateAndEndingAfterDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
        final LocalDate validFrom = priceInfo.getValidFrom();
        boolean startDateIsAfterOrEqualsValidFrom = DateUtility.dateIsAfterOrEqualsGivenDate(validFrom, startDate);
        boolean validFromIsAfterEndDate = DateUtility.dateIsAfterGivenDate(endDate, validFrom);
        return startDateIsAfterOrEqualsValidFrom && validFromIsAfterEndDate;
    }

    public boolean isPriceInfoStartingBeforeDateAndEndingBeforeDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
        boolean validFromIsAfterOrEqualsStartDate = DateUtility.dateIsAfterOrEqualsGivenDate(startDate, priceInfo.getValidFrom());
        boolean startDateIsAfterValidTo = DateUtility.dateIsAfterGivenDate(priceInfo.getValidTo(), startDate);
        return validFromIsAfterOrEqualsStartDate && startDateIsAfterValidTo;
    }

    public PriceHierarchy filterUnitOfPriceByActiveStatus(final PriceHierarchy priceHierarchy) {
        final List<PriceByUnitOfPrice> filteredUnitOfPriceList =  priceHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> priceByUnitOfPrice.isActive()).collect(Collectors.toList());
        if (filteredUnitOfPriceList.size() > 1) {
            logger.error("More than one active unit of price found");
            throw new RuntimeException("Internal Server Error");
        } else {
            priceHierarchy.setPriceByUnitOfPriceList(filteredUnitOfPriceList);
        }
        return priceHierarchy;
    }

}
