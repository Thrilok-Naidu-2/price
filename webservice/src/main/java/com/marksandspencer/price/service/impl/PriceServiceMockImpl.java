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
	public Price getPriceByArticleNo(final String articleNo) {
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
	public boolean existsByArticleNo(final String articleNo) {
		return false;
	}

	@Override
	public void deleteByArticleNo(final String articleNo) {
	}

	@Override
	public Price getPriceByArticleNoAndPriceHierarchy(final String priceId, final String priceHierarchy) {
		return PriceFactory.getPrice();
	}

    @Override
    public Price getPriceByArticleNoAndStartDateAndEndateAndPriceHierarchy(final String articleNo, final String startDate, final String endDate, final String priceHierarchy) {
        return PriceFactory.getPrice();
    }
}
