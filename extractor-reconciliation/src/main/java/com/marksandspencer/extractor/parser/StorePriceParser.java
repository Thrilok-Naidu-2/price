package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;


@Component
@Qualifier("StorePrice")
public class StorePriceParser extends GenericPriceParser {

    private static final int STORE_SITE_NO_LENGTH = 4;

    public StorePriceParser(final CacheLoader cacheLoader) {
        super(cacheLoader);
    }

    protected LocalDate parseDate(final String date) {
        return LocalDate.parse(date, DateTimeFormatter.ISO_DATE);
    }

    protected  String getIdocNumber(final PriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }

    protected String getNodeId(String tempSiteNo) {
        String siteNo = StringUtils.right(tempSiteNo, STORE_SITE_NO_LENGTH);
        return getGln(siteNo);
    }

    private String getGln(String sapSiteCode) {
        List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
        List<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache = cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> null != glnToSapSiteCode.getValue() && glnToSapSiteCode.getValue().equals(sapSiteCode)).collect(Collectors.toList());
        if (filteredGlnToSapSiteCodeCache.isEmpty()) {
            return null;
        }
        String id = filteredGlnToSapSiteCodeCache.stream().findAny().get().getId();
        return id;
    }
}
