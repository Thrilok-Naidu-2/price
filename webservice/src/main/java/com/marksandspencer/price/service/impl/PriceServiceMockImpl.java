package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class PriceServiceMockImpl implements PriceService {

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		return PriceFactory.getPriceList();
	}

	@Override
	public Price getPriceByProductId(final String productId) {
		return PriceFactory.getPrice();
	}

	@Override
	public Price addPrice(final Price price) {
		return PriceFactory.getPrice();
	}

	@Override
	public Price updatePrice(final Price price) {
		return PriceFactory.getPrice();
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return false;
	}

	@Override
	public void deleteByProductId(final String productId) {
	}

    public Price getPriceByProductIdAndHierarchyTypeAndValidityDates(final String productId, final PriceHierarchy.HierarchyType hierarchyType, final String startDate, final String endDate) {
        return PriceFactory.getPrice();
    }

	@Override
	public List<Price> getPricesByProductIdsAndHierarchyTypeAndValidityDates(final List<String> productIds, final PriceHierarchy.HierarchyType priceHierarchy, final String startDate, final String endDate) {
		return Arrays.asList(PriceFactory.getPrice());
	}
}
