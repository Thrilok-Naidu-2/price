package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.component.PriceConstants;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.domain.ProductCatchweightCache;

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

    public static List<ProductCatchweightCache> getProductCatchweight() {
        ProductCatchweightCache productCatchweightCache = new ProductCatchweightCache();
        productCatchweightCache.setId(PriceValues.ARTICLE_NUMBER);
        productCatchweightCache.setValue(PriceEnums.Catchweight.CATCHWEIGHT.value());

        ProductCatchweightCache productCatchweightCache1 = new ProductCatchweightCache();
        productCatchweightCache1.setId(PriceValues.ARTICLE_NUMBER1);
        productCatchweightCache1.setValue(PriceEnums.Catchweight.NOT_DEFINED.value());


        List<ProductCatchweightCache> productCatchweightCacheList = new ArrayList<>();
        productCatchweightCacheList.add(productCatchweightCache);
        productCatchweightCacheList.add(productCatchweightCache1);

        return productCatchweightCacheList;
    }

}
