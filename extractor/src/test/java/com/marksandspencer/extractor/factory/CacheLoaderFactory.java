package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;

import java.util.ArrayList;
import java.util.List;

public class CacheLoaderFactory {

    public static List<GlnToSapSiteCodeCache> getGlnToSapSiteCode() {
        GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache.setId("001001001");
        glnToSapSiteCodeCache.setValue("2148");

        GlnToSapSiteCodeCache glnToSapSiteCodeCache1 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache1.setId("002001002");
        glnToSapSiteCodeCache1.setValue("000456");

        List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheList = new ArrayList<>();
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache);
        glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache1);

        return glnToSapSiteCodeCacheList;
    }

}
