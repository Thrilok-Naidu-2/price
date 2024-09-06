package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;

import java.util.ArrayList;
import java.util.List;

public class CacheLoaderFactory {

    public static List<GlnToPriceListCache> getGlnToPricelist() {
        GlnToPriceListCache glnToPriceListCache = new GlnToPriceListCache();
        glnToPriceListCache.setId("5012068055262");
        glnToPriceListCache.setValue("21");

        GlnToPriceListCache glnToPriceListCache1 = new GlnToPriceListCache();
        glnToPriceListCache1.setId("5012068000781");
        glnToPriceListCache1.setValue("21");

        List<GlnToPriceListCache> glnToPriceListCacheList = new ArrayList<>();
        glnToPriceListCacheList.add(glnToPriceListCache);
        glnToPriceListCacheList.add(glnToPriceListCache1);

        return glnToPriceListCacheList;
    }

    public static List<GlnToSapSiteCodeCache> getGlnToSapSiteCode() {
        GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache.setId("5012068055262");
        glnToSapSiteCodeCache.setValue("5526");

        GlnToSapSiteCodeCache glnToSapSiteCodeCache1 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache1.setId("5012068000781");
        glnToSapSiteCodeCache1.setValue("0078");

        List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheList = new ArrayList<>();
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache);
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache1);

        return glnToSapSiteCodeCacheList;
    }
}
