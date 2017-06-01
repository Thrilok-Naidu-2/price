package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PriceService {

	Page<PriceListing> getPricesListings(final Pageable pageable);

	Price getPriceByArticleNo(final String articleNo);

	Price addPrice(final Price price);

	Price updatePrice(final Price price);

	boolean existsByArticleNo(final String articleNo);

	void deleteByArticleNo(final String articleNo);

	Price getPriceByArticleNoAndPriceHierarchy(final String articleNo, final String priceHierarchy);

    Price getPriceByArticleNoAndStartDateAndEndateAndPriceHierarchy(final String articleNo, final String startDate, final String endDate, final String priceHierarchy);
}
