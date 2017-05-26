package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PriceServiceMockImpl implements PriceService {

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		return PriceFactory.getPriceList();
	}

	@Override
	public Price getPriceByPriceId(final String priceId) {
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
	public boolean existsByPriceId(final String priceId) {
		return false;
	}

	@Override
	public void deleteByPriceId(final String priceId) {
	}

	@Override
	public Price getPriceByIdAndPriceHierarchy(String priceId, String priceHierarchy) {
		return PriceFactory.getPrice();
	}
}
