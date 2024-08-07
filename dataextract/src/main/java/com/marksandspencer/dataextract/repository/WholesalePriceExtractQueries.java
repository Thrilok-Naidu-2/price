package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.WholesalePrice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class WholesalePriceExtractQueries implements DataExtractQueries<WholesalePrice> {

    private final WholesalePriceRepository wholesalePriceRepository;

    @Autowired
    public WholesalePriceExtractQueries(final WholesalePriceRepository wholesalePriceRepository) {
        this.wholesalePriceRepository = wholesalePriceRepository;
    }

    @Override
    public long count(String nodeId, String level, Date date, List<String> stores) {
        return wholesalePriceRepository.count(nodeId, level, date, stores);
    }

    @Override
    public Page<WholesalePrice> findAll(Pageable pageable) {
        return wholesalePriceRepository.findAll(pageable);
    }

    @Override
    public  Page<WholesalePrice> findPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores, Pageable pageable) {
        return wholesalePriceRepository.findPriceBySalesOrgAndPriceListForDate(nodeId, level, date, stores, pageable);
    }
}

