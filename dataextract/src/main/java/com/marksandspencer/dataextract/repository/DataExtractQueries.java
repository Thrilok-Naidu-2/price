package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.RetailPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

public interface DataExtractQueries<T> {

	long count();

	Page<T> findAll(Pageable pageable);

	Page<T> findPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores);
}
