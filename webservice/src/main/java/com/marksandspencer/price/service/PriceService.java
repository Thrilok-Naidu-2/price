package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.FuturePriceListingByStartDate;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PriceService {

	List<Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate);

	List<Price> getPricesByLastRetailPrice(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate);

	com.marksandspencer.price.domain.mapper.objects.current.Price getCurrentPrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate today);

	Price getPrice(final String productId);

	Price getPrice(final String productId, final PriceEnums.Level level, final String nodeId,  final LocalDate startDate, final LocalDate endDate);

    // new endpoint future list of prices from start date
	Page<PriceListingByStartDate> getPricesByStartDate(final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable);

	Page<FuturePriceListingByStartDate> getFuturePriceByStartDate(final PriceEnums.AssortmentListTypeTarget assortmentListType, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable);

	boolean isValidNodeId(String nodeId, PriceEnums.Level level, String priceType);

	boolean isValidNodeIdForLevel(String nodeId, PriceEnums.Level level, String priceType);

	boolean isValidStartDateRange(final LocalDate startDate, final LocalDate endDate);

	boolean isValidStartDateRangeForFuturePrice(final LocalDate startDate, final LocalDate endDate);

	Page<com.marksandspencer.price.domain.mapper.objects.Price> getPriceListingByLastUpdatedDate(String updatedFromDate, String updatedToDate, Pageable pageable);

	com.marksandspencer.price.domain.mapper.objects.current.Price getLastRetailPrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate today);

	List<com.marksandspencer.price.domain.mapper.objects.current.Price> getCurrentPricesByLastRetailPrice(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate today);

	List<com.marksandspencer.price.domain.mapper.objects.current.Price> getCurrentPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate today);

}
