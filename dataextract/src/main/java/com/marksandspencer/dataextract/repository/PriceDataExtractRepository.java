package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Price;

import java.util.Date;
import java.util.List;

public interface PriceDataExtractRepository {

	List<? extends Price> findPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores);
}
