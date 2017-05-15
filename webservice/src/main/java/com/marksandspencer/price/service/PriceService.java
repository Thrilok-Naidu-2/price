package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PriceService {

	Page<PriceListing> getPricesListings(final Pageable pageable);

	Price getPriceByPriceId(final String productId);

	Price addPrice(final Price product);

	Price updatePrice(final Price product);

	boolean existsByPriceId(final String priceId);

	void deleteByPriceId(final String priceId);
}
