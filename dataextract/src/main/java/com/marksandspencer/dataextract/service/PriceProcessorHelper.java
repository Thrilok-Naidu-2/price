package com.marksandspencer.dataextract.service;

import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToOrganisationCache;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceProcessorHelper {

    private final CacheLoader cacheLoader;

    private static final String ORGANIZATION_ID = "1000";

    @Autowired
    public PriceProcessorHelper(final CacheLoader cacheLoader) {
        this.cacheLoader = cacheLoader;
    }

    public String getStoresForPriceListAndPriceList(final String priceListId) {
        List<String> stores = getStoresForPriceList(priceListId);
        if (ORGANIZATION_ID.equals(priceListId)) {
            stores.addAll(getGlnForOrganization(priceListId));
        }
        stores.add(priceListId);
        StringBuilder storeandPriceList = new StringBuilder();
        for (String storeId : stores) {
            storeandPriceList.append("'" + storeId + "',");
        }
        storeandPriceList.deleteCharAt(storeandPriceList.length() - 1);
        return storeandPriceList.toString();
    }

    public List<String> getStoresForPriceList(final String priceList) {
        List<String> glnForPriceList = getGlnForPriceList(priceList);
        return glnForPriceList;
    }

    private List<String> getGlnForPriceList(final String priceList) {
        List<GlnToPriceListCache> cacheLoaderGlnToPriceListCacheList = cacheLoader.getGlnToPriceListCacheList();
        List<String> filteredGlns = cacheLoaderGlnToPriceListCacheList.stream().filter(glnToPrice -> isGlnCorrespondingToPriceList(glnToPrice, priceList)).map(glnToPriceFiltered -> glnToPriceFiltered.getId()).collect(Collectors.toList());
        return filteredGlns;
    }

    private List<String> getGlnForOrganization(final String priceList) {
        List<GlnToOrganisationCache> cacheLoaderGlnToOrganisationCacheList = cacheLoader.getGlnToOrganisationCacheList();
        List<String> filteredGlns = cacheLoaderGlnToOrganisationCacheList.stream().filter(glnToPrice -> isGlnCorrespondingToOrganization(glnToPrice, priceList)).map(glnToPriceFiltered -> glnToPriceFiltered.getId()).collect(Collectors.toList());
        return filteredGlns;
    }

    private boolean isGlnCorrespondingToPriceList(final GlnToPriceListCache glnToPriceList, final String priceList) {
        return glnToPriceList != null && glnToPriceList.getValue() != null && glnToPriceList.getValue().equals(priceList);
    }

    private boolean isGlnCorrespondingToOrganization(final GlnToOrganisationCache glnToOrganization, final String organizaqtion) {
        return glnToOrganization != null && glnToOrganization.getValue() != null && glnToOrganization.getValue().equals(organizaqtion);
    }

}
