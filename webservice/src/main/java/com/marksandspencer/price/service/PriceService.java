package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.PriceListingResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PriceService {

	Page<PriceListing> getPricesListings(final Pageable pageable);

	List<Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate);

	com.marksandspencer.price.domain.mapper.objects.current.Price getCurrentPrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate today);

	Price getPrice(final String productId);

	Price getPrice(final String productId, final PriceEnums.Level level, final String nodeId,  final LocalDate startDate, final LocalDate endDate);

    boolean isRequestForMinPrice(String nodeId, PriceEnums.Level level);

    // new endpoint future list of prices from start date
	Page<PriceListingResponse> getPricesByStartDate(final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final Pageable pageable);

	boolean isValidNodeId(String nodeId, PriceEnums.Level level, String priceType);
}
