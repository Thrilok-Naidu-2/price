package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.RetailPrice;
import org.springframework.stereotype.Component;

@Component
public class RetailPriceExtractQueries implements DataExtractQueries<RetailPrice> {

    private final RetailPriceRepository retailPriceRepository;

    public RetailPriceExtractQueries(RetailPriceRepository retailPriceRepository) {
        this.retailPriceRepository = retailPriceRepository;
    }

    @Override
    public long count() {
        return 0;
    }
}
