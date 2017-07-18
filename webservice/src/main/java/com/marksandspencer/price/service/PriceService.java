package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceListing;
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

	List<Price> getPricesByProductIdsAndHierarchyTypeAndValidityDates(final List<String> productIds, final PriceHierarchy.HierarchyType hierarchyType, final String startDate, final String endDate);

    Price getPriceByProductIdAndHierarchyTypeAndValidityDates(final String productId, final PriceHierarchy.HierarchyType hierarchyType, final String startDate, final String endDate);
}
