package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.processor.FilteredPriceEventUpdateProcessor;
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

    public StorePriceParser(final CacheLoader cacheLoader, FilteredPriceEventUpdateProcessor filteredPriceEventUpdateProcessor) {
        super(cacheLoader, filteredPriceEventUpdateProcessor);
    }

    protected String getNodeId(String tempSiteNo) {
        String siteNo = StringUtils.right(tempSiteNo, STORE_SITE_NO_LENGTH);
        return getGln(siteNo);
    }

    protected PriceEnums.Level getPriceLevel(final String nodeId) {
        return PriceEnums.Level.STORE;
    }

    protected LocalDate parseDate(final String date) {
        return LocalDate.parse(date, DateTimeFormatter.ISO_DATE);
    }

    protected String getIdocNumber(final PriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }

    private String getGln(String sapSiteCode) {
        List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
        List<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache = cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> null != glnToSapSiteCode.getValue() && glnToSapSiteCode.getValue().equals(sapSiteCode)).collect(Collectors.toList());
        if (filteredGlnToSapSiteCodeCache.isEmpty()) {
            return null;
        }
        return filteredGlnToSapSiteCodeCache.stream().findAny().get().getId();
    }

}
