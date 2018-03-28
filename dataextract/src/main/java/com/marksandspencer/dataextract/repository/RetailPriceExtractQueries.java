package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.RetailPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class RetailPriceExtractQueries implements DataExtractQueries<RetailPrice> {

    private final RetailPriceRepository retailPriceRepository;

    public RetailPriceExtractQueries(RetailPriceRepository retailPriceRepository) {
        this.retailPriceRepository = retailPriceRepository;
    }

    @Override
    public long count(String nodeId, String level, Date date, List<String> stores) {
        return retailPriceRepository.count(nodeId, level, date, stores);
    }

    @Override
    public Page<RetailPrice> findAll(Pageable pageable) {
        return retailPriceRepository.findAll(pageable);
    }

    @Override
    public Page<RetailPrice> findPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores, Pageable pageable) {
        return retailPriceRepository.findPriceBySalesOrgAndPriceListForDate(nodeId, level, date, stores, pageable);
    }
}
