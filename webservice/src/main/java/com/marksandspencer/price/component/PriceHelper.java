package com.marksandspencer.price.component;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceHierarchy;



import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToOrganisationCache;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.domain.PriceListToOrganisationCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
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

    public RetailPrice getPriceListPrice(final String productId, final String nodeId) {
        RetailPrice price = priceRepository.findByProductIdAndNodeId(productId, nodeId);
        if (price == null) {
            throw new NoPriceFoundException("Price for product with id " + productId + " and nodeId " + nodeId + "was not found.");
        }
        RetailPrice priceFilteredByNodeId = filterPriceByNodeId(price, nodeId);
        return priceFilteredByNodeId;

    }

    public RetailPrice filterPriceByNodeId(final RetailPrice price, final String nodeId) {
//		price.setPriceHierarchies(price.getPriceHierarchies().stream().filter(priceHierarchy -> nodeId.equals(priceHierarchy.getNodeId())).collect(Collectors.toList()));
        List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies().stream().filter(priceHierarchy -> nodeId.equals(priceHierarchy.getNodeId())).collect(Collectors.toList());
        List<PriceHierarchy> filteredPriceHierarchies = priceHierarchies.stream().map(priceHierarchy -> filterPriceHierByEmptyPriceInfoList(priceHierarchy)).collect(Collectors.toList());
        filteredPriceHierarchies.removeIf(Objects::isNull);
        price.setPriceHierarchies(filteredPriceHierarchies);
        return price;
    }

    private PriceHierarchy filterPriceHierByEmptyPriceInfoList(PriceHierarchy priceHierarchy) {
        final List<PriceByUnitOfPrice> filteredUnitOfPriceList = priceHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
        if (filteredUnitOfPriceList.size() > 1) {
            logger.error("More than one active unit of price found");
            throw new RuntimeException("Internal Server Error");
        } else if (!filteredUnitOfPriceList.isEmpty()) {
            final List<PriceByCurrency> filteredPriceByCurrency = filteredUnitOfPriceList.get(0).getPriceByCurrency().stream().filter(priceByCurrency -> !priceByCurrency.getPriceInfoList().isEmpty()).collect(Collectors.toList());
            if (filteredPriceByCurrency.isEmpty()) {
                logger.info("priceInfoList is empty");
                return null;
            }
        }
        return priceHierarchy;
    }

    public List<RetailPrice> filterPricesByNodeId(final List<RetailPrice> priceList, final String nodeId) {
//        return priceList == null ? Collections.emptyList() : priceList.stream().map(price -> filterPriceByNodeId(price, nodeId)).collect(Collectors.toList());
        if (priceList == null) {
            return Collections.emptyList();
        } else {
            List<RetailPrice> filteredPrices = priceList.stream().map(price -> filterPriceByNodeId(price, nodeId)).collect(Collectors.toList());
            filteredPrices.removeIf(retailPrice -> retailPrice.getPriceHierarchies().isEmpty());
            return filteredPrices;
        }
    }

    public String getOrganisationIdFromGln(final String nodeId) {
        List<GlnToOrganisationCache> cacheLoaderPriceListToOrganisationCacheList = cacheLoader.getGlnToOrganisationCacheList();
        List<GlnToOrganisationCache> filteredPriceListToOrganisationCache = cacheLoaderPriceListToOrganisationCacheList.stream().filter(PriceListToOrganisation -> PriceListToOrganisation.getId().equals(nodeId)).collect(Collectors.toList());
        if (filteredPriceListToOrganisationCache.isEmpty()) {
            throw new NoPriceFoundException("No Organisation Found for GLN" + nodeId);
        }
        return filteredPriceListToOrganisationCache.stream().findAny().get().getValue();
    }

    public String getPriceListId(String gln) {
        List<GlnToPriceListCache> cacheLoaderGlnToPriceListCacheList = cacheLoader.getGlnToPriceListCacheList();
        List<GlnToPriceListCache> filteredGlnToPriceListCache = cacheLoaderGlnToPriceListCacheList.stream().filter(glnToPriceList -> glnToPriceList.getId().equals(gln)).collect(Collectors.toList());
        if (filteredGlnToPriceListCache.isEmpty()) {
            throw new NoPriceFoundException("No PriceList Found for GLN" + gln);
        }
        return filteredGlnToPriceListCache.stream().findAny().get().getValue();
    }

    public String getOrganisationIdFromPriceList(final String nodeId) {
        List<PriceListToOrganisationCache> cacheLoaderPriceListToOrganisationCacheList = cacheLoader.getPriceListToOrganisationCacheList();
        List<PriceListToOrganisationCache> filteredPriceListToOrganisationCache = cacheLoaderPriceListToOrganisationCacheList.stream().filter(PriceListToOrganisation -> PriceListToOrganisation.getId().equals(nodeId)).collect(Collectors.toList());
        if (filteredPriceListToOrganisationCache.isEmpty()) {
            throw new NoPriceFoundException("No Organisation Found for PriceList" + nodeId);
        }
        return filteredPriceListToOrganisationCache.stream().findAny().get().getValue();
    }

    public String getSapSiteCode(String gln) {
        List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
        List<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache = cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> glnToSapSiteCode.getId().equals(gln)).collect(Collectors.toList());
        if (filteredGlnToSapSiteCodeCache.isEmpty()) {
            return null;
        }
        return filteredGlnToSapSiteCodeCache.stream().findAny().get().getValue();
    }

    public String getGln(String sapSiteCode) {
        List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
        List<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache = cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> null != glnToSapSiteCode.getValue() && glnToSapSiteCode.getValue().equals(sapSiteCode)).collect(Collectors.toList());
        if (filteredGlnToSapSiteCodeCache.isEmpty()) {
            return null;
        }
        return filteredGlnToSapSiteCodeCache.stream().findAny().get().getId();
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
        } else if (nodeId.equalsIgnoreCase(Constant.OUTLET_PRICELISTID)) {
            hierarchyType = Constant.OUTLET;
        }
        if (hierarchyType == null) {
            throw new RuntimeException("No hierarchyType Found for nodeId" + nodeId);
        }
        return hierarchyType;
    }

    // wholesale price

    public WholesalePrice filterWholesalePriceByNodeId(final WholesalePrice wholesaleprice,
                                                       final String nodeId) {
        wholesaleprice.setPriceHierarchies(wholesaleprice.getPriceHierarchies().stream().filter(priceHierarchy -> nodeId.equals(priceHierarchy.getNodeId())).collect(Collectors.toList()));
        return wholesaleprice;
    }

    public List<WholesalePrice> filterWholesalePricesByNodeId(final List<WholesalePrice> priceList,
                                                              final String nodeId) {
        return priceList == null ? Collections.emptyList() : priceList.stream().map(price -> filterWholesalePriceByNodeId(price, nodeId)).collect(Collectors.toList());
    }
}
