package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.service.M031Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Qualifier("RetailPrice")
public class RetailPriceParser extends GenericPriceParser {

    @Autowired
    private M031Service m031Service;

    public RetailPriceParser(final CacheLoader cacheLoader) {
        super(cacheLoader);
    }

    protected LocalDate parseDate(final String date) {
        return DateUtils.parseStringIntoLocalDate(date);
    }

    protected  String getIdocNumber(final PriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }

    protected String getNodeId(final String siteNo) throws Exception {
        return m031Service.getPriceListFromSiteRef(siteNo);
    }

}
