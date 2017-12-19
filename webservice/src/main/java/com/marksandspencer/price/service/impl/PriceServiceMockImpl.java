package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class PriceServiceMockImpl implements PriceService {

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		return PriceFactory.getPriceList();
	}

	@Override
	public Price getPrice(final String productId) {
		return PriceFactory.getPrice();
	}

    public Price getPrice(final String productId, final PriceHierarchy.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
        return PriceFactory.getPrice();
    }

	@Override
	public List<Price> getPrices(final List<String> productIds, final PriceHierarchy.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		return Arrays.asList(PriceFactory.getPrice());
	}

	@Override
	public String getPriceHistory(String productId, final PriceHierarchy.Level level, final String nodeId, LocalDate startDate, LocalDate endDate) {
		return PriceFactory.getPrice().toString();
	}

	@Override
	public String getPriceHistories(ProductIds productIds, final PriceHierarchy.Level level, final String nodeId, LocalDate startDate, LocalDate endDate) {
		return PriceFactory.getPrice().toString();
	}
}
