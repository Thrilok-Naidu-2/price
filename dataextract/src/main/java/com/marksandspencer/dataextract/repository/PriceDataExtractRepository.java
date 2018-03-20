package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.Price;
import org.springframework.data.domain.Page;

import java.util.Date;
import java.util.List;

public interface PriceDataExtractRepository {

	Page<? extends Price> findPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores);
}
