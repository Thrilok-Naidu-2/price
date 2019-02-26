package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.kafka.PricedArticle;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import net.logstash.logback.encoder.org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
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

    protected String getNodeId(final PricedArticle pricedArticle) {
        String siteNo = StringUtils.right(pricedArticle.getSiteNo(), STORE_SITE_NO_LENGTH);
        return getGln(siteNo);
    }

    protected PriceEnums.Level getPriceLevel(final String nodeId) {
        return PriceEnums.Level.STORE;
    }

    protected LocalDate parseDate(final String date) {
        return LocalDate.parse(date, DateTimeFormatter.ISO_DATE);
    }

    protected  String getIdocNumber(final PriceMessage priceMessage) {
        //TODO
        return priceMessage.getIdocNumber();
    }

    private String getGln(String sapSiteCode) {
        List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
        List<GlnToSapSiteCodeCache> filteredGlnToSapSiteCodeCache =  cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> null != glnToSapSiteCode.getValue() && glnToSapSiteCode.getValue().equals(sapSiteCode)).collect(Collectors.toList());
        if (filteredGlnToSapSiteCodeCache.isEmpty()) {
            return null;
        }
        return filteredGlnToSapSiteCodeCache.stream().findAny().get().getId();
    }

}
