package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PriceService {

	Page<PriceListing> getPricesListings(final Pageable pageable);

	List<Price> getPrices(final List<String> productIds, final PriceHierarchy.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate);

	Price getPrice(final String productId);

	Price getPrice(final String productId, final PriceHierarchy.Level level, final String nodeId,  final LocalDate startDate, final LocalDate endDate);

	String getPriceHistory(final String productId, final PriceHierarchy.Level level, final String nodeId,  final LocalDate startDate, final LocalDate endDate);

	String getPriceHistories(final ProductIds productIds, final PriceHierarchy.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate);
}
