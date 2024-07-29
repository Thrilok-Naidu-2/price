package com.marksandspencer.price.factory;

import com.marksandspencer.utils.middleware.domain.GlnToOrganisationCache;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;

import java.util.ArrayList;
import java.util.List;

public class CacheLoaderFactory {

    private CacheLoaderFactory() {}

    public static List<GlnToPriceListCache> getGlnToPricelist() {
        GlnToPriceListCache glnToPriceListCache = new GlnToPriceListCache();
        glnToPriceListCache.setId("001001001");
        glnToPriceListCache.setValue("1000");

        GlnToPriceListCache glnToPriceListCache1 = new GlnToPriceListCache();
        glnToPriceListCache1.setId("002001002");
        glnToPriceListCache1.setValue("05");

        List<GlnToPriceListCache> glnToPriceListCacheList = new ArrayList<>();
        glnToPriceListCacheList.add(glnToPriceListCache);
        glnToPriceListCacheList.add(glnToPriceListCache1);

        return glnToPriceListCacheList;
    }

    public static List<GlnToOrganisationCache> getGlnToOrganisation() {
        GlnToOrganisationCache glnToOrganisationCache = new GlnToOrganisationCache();
        glnToOrganisationCache.setId("30");
        glnToOrganisationCache.setValue("1000");

        GlnToOrganisationCache glnToOrganisationCache1 = new GlnToOrganisationCache();
        glnToOrganisationCache1.setId("31");
        glnToOrganisationCache1.setValue("6000");

        List<GlnToOrganisationCache> glnToOrganisationCacheList = new ArrayList<>();
        glnToOrganisationCacheList.add(glnToOrganisationCache);
        glnToOrganisationCacheList.add(glnToOrganisationCache1);

        return glnToOrganisationCacheList;
    }

    public static List<GlnToSapSiteCodeCache> getGlnToSapSiteCode() {
        GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache.setId("001001001");
        glnToSapSiteCodeCache.setValue("000123");

        GlnToSapSiteCodeCache glnToSapSiteCodeCache1 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache1.setId("002001002");
        glnToSapSiteCodeCache1.setValue("000456");

        List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheList = new ArrayList<>();
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache);
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache1);

        return glnToSapSiteCodeCacheList;
    }
}
