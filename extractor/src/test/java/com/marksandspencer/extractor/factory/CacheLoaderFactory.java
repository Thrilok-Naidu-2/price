package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;

import java.util.ArrayList;
import java.util.List;

public class CacheLoaderFactory {

    public static List<GlnToSapSiteCodeCache> getGlnToSapSiteCode() {
        GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache.setId(PriceValues.GLN);
        glnToSapSiteCodeCache.setValue(PriceValues.STORE_ID);

        GlnToSapSiteCodeCache glnToSapSiteCodeCache1 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache1.setId(PriceValues.GLN_1);
        glnToSapSiteCodeCache1.setValue(PriceValues.STORE_ID_1);

        List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheList = new ArrayList<>();
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache);
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache1);

        return glnToSapSiteCodeCacheList;
    }

}
