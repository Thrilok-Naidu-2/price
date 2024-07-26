package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.marksandspencer.extractor.processor.FilteredPriceEventUpdateProcessor;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Qualifier("RetailPrice")
public class RetailPriceParser extends GenericPriceParser {

    @Autowired
    private M031Service m031Service;

    @Autowired
    private M032Service m032Service;

    public RetailPriceParser(final CacheLoader cacheLoader, FilteredPriceEventUpdateProcessor filteredPriceEventUpdateProcessor) {
        super(cacheLoader, filteredPriceEventUpdateProcessor);
    }


    protected String getNodeId(final String siteNo) throws Exception {
        return m031Service.getPriceListFromSiteRef(siteNo);
    }

    protected PriceEnums.Level getPriceLevel(final String nodeId) {
        try {
            final boolean isOrganisationPriceLevel = m032Service.contains(nodeId);
            return isOrganisationPriceLevel ? PriceEnums.Level.ORGANISATION : PriceEnums.Level.PRICELIST;
        } catch (final Exception e) {
            throw new PriceRuntimeExtractorException("Exception While getting price level from M032 ", e);
        }
    }

    protected LocalDate parseDate(final String date) {
        return DateUtils.parseStringIntoLocalDate(date);
    }

    protected  String getIdocNumber(final PriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }

}
