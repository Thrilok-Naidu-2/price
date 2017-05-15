package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceServiceMockImpl implements PriceService {

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		return PriceFactory.getPriceList();
	}

	@Override
	public Price getPriceByPriceId(String productId) {
		return PriceFactory.getPrice();
	}

	@Override
	public Price addPrice(Price product) {
		return PriceFactory.getPrice();
	}

	@Override
	public Price updatePrice(Price product) {
		return PriceFactory.getPrice();
	}

	@Override
	public boolean existsByPriceId(String priceId) {
		return false;
	}

	@Override
	public void deleteByPriceId(String priceId) {
	}
}
