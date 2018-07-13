package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.kafka.PricedArticle;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import net.logstash.logback.encoder.org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@Qualifier("StorePrice")
public class StorePriceParser extends GenericPriceParser {

    private static final int STORE_SITE_NO_LENGTH = 4;

    protected String getNodeId(final PricedArticle pricedArticle) {
        return StringUtils.right(pricedArticle.getSiteNo(), STORE_SITE_NO_LENGTH);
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

}
