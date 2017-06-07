package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PriceService {

	Page<PriceListing> getPricesListings(final Pageable pageable);

	Price getPriceByProductId(final String productId);

	Price addPrice(final Price price);

	Price updatePrice(final Price price);

	boolean existsByProductId(final String productId);

	void deleteByProductId(final String productId);

	List<Price> getPricesByProductIdsAndStartDateAndEndateAndPriceHierarchy(final List<String> productIds, final String priceHierarchy, final String startDate, final String endDate);

    Price getPriceByProductIdAndStartDateAndEndateAndPriceHierarchy(final String productId, final String startDate, final String endDate, final String priceHierarchy);
}
