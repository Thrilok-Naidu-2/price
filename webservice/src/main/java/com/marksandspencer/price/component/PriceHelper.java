package com.marksandspencer.price.component;

import com.marksandspencer.price.cache.CacheLoader;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.cache.GlnToPriceListCache;
import com.marksandspencer.price.domain.cache.GlnToSapSiteCodeCache;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.PriceRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceHelper {

	private final PriceRepository priceRepository;

	private final CacheLoader cacheLoader;

	public PriceHelper(PriceRepository priceRepository, CacheLoader cacheLoader) {
		this.priceRepository = priceRepository;
		this.cacheLoader = cacheLoader;
	}

	public List<String> getProductIdsWithStorePriceNotPresent(final List<String> productIds, final List<Price> prices) {
		List<String> productIdList = prices.stream().map(price -> price.getProductId()).collect(Collectors.toList());
		List<String> priceListProductId = productIds.stream().filter(productId -> !productIdList.contains(productId)).collect(Collectors.toList());
		return priceListProductId;
	}

	public  Price getPriceListPrice(final String productId, final String nodeId) {
		Price price = priceRepository.findByProductIdAndNodeId(productId, nodeId);
		if (price == null) {
			throw new NoPriceFoundException("Price for product with id " + productId + " and nodeId " + nodeId + "was not found.");
		}
		Price priceFilteredByNodeId = filterPriceByNodeId(price, nodeId);
		return priceFilteredByNodeId;

	}

	public Price filterPriceByNodeId(final Price price, final String nodeId) {
		price.setPriceHierarchies(price.getPriceHierarchies().stream().filter(priceHierarchy -> nodeId.equals(priceHierarchy.getNodeId())).collect(Collectors.toList()));
		return price;
	}

	public String getPriceListId(String gln) {
		List<GlnToPriceListCache> cacheLoaderGlnToPriceListCacheList = cacheLoader.getGlnToPriceListCacheList();
		List<GlnToPriceListCache> filteredGlnToPriceListCache = cacheLoaderGlnToPriceListCacheList.stream().filter(glnToPriceList -> glnToPriceList.getId().equals(gln)).collect(Collectors.toList());
		if (filteredGlnToPriceListCache.isEmpty()) {
			throw new RuntimeException("No PriceList Found for GLN" + gln);
		}
		return filteredGlnToPriceListCache.stream().findAny().get().getValue();
	}

	public String getSapSiteCode(String gln) {
		List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
		List<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache =  cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> glnToSapSiteCode.getId().equals(gln)).collect(Collectors.toList());
		if (filteredGlnToSapSiteCodeCache.isEmpty()) {
			throw new RuntimeException("No Sap SiteCode Found for GLN" + gln);
		}
		return filteredGlnToSapSiteCodeCache.stream().findAny().get().getValue();
	}

	public List<Price> getPriceListPriceForProductsNotHavingStorePrice(List<Price> prices, List<String> productIds, String nodeId) {
		List<String> priceListProductId = getProductIdsWithStorePriceNotPresent(productIds, prices);
		String priceListId = getPriceListId(nodeId);
		List<Price> pricelistPrice = priceRepository.findByProductIdInAndNodeId(priceListProductId, priceListId).stream().map(price -> filterPriceByNodeId(price, priceListId)).collect(Collectors.toList());
		return pricelistPrice;
	}

	public List<Price> getOrganisationPriceForProductsNotHavingPriceListPrice(List<Price> prices, List<String> productIds) {
		List<String> organisationProductIdList = getProductIdsWithStorePriceNotPresent(productIds, prices);
		String organisationId = Constant.ORGANISATION_ID_DEFAULT;
		List<Price> organisationPrice = priceRepository.findByProductIdInAndNodeId(organisationProductIdList, organisationId).stream().map(price -> filterPriceByNodeId(price, organisationId)).collect(Collectors.toList());
		return organisationPrice;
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
}
