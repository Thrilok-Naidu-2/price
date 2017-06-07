package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.exception.PriceAlreadyExistsException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

	public PriceServiceImpl(final PriceRepository priceRepository) {
		this.priceRepository = priceRepository;
	}

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		final Page<Price> pagePrice = priceRepository.findAll(pageable);
		final Page<PriceListing> pagePriceListing = pagePrice.map(r -> new PriceListing(r.getProductId(), r.getSiteNo(), r.getPriceInfoList().get(0).getCurrency()));
		return pagePriceListing;
	}

	@Override
	public Price getPriceByProductId(final String productId) {
		return priceRepository.findByProductId(productId);
	}

	@Override
	public Price addPrice(final Price price) {
		if (this.existsByProductId(price.getProductId())) {
			throw new PriceAlreadyExistsException("The given price already exists");
		}
		save(price);
		return price;
	}

	@Override
	public Price updatePrice(final Price price) {
		if (this.existsByProductId(price.getProductId())) {
			price.setProductId(this.getPriceByProductId(price.getProductId()).getProductId());
			save(price);
		} else {
			throw new NoPriceFoundException("Unable to find the given Price:" + price.getProductId());
		}
		return price;
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return priceRepository.findByProductId(productId) != null && StringUtils.isNotEmpty(priceRepository.findByProductId(productId).getProductId());
	}

	@Override
	public void deleteByProductId(final String productId) {
		priceRepository.delete(priceRepository.findByProductId(productId).getProductId());
	}

	private void save(final Price price) {
		priceRepository.save(price);
    }

	@Override
	public Price getPriceByProductIdAndStartDateAndEndateAndPriceHierarchy(final String productId, final String priceHierarchy, final String startDate, final String endDate) {
		if ((startDate != null && !startDate.isEmpty()) && (endDate != null && !endDate.isEmpty())){
			return priceRepository.findByProductIdAndPriceHierarchyAndStartDateAndEndate(productId, priceHierarchy, startDate, endDate);
		} else {
			return priceRepository.findByProductIdAndPriceHierarchy(productId, priceHierarchy);
		}
	}

	@Override
	public List<Price> getPricesByProductIdsAndStartDateAndEndateAndPriceHierarchy(final List<String> productIds, final String priceHierarchy, final String startDate, final String endDate) {
		if ((startDate != null && !startDate.isEmpty()) && (endDate != null && !endDate.isEmpty())){
			return priceRepository.findByProductIdInAndPriceHierarchyAndStartDateAndEndate(productIds, priceHierarchy, startDate, endDate);
			} else {

			List<Price> prices =priceRepository.findByProductIdInAndPriceHierarchy(productIds, priceHierarchy);

			return priceRepository.findByProductIdInAndPriceHierarchy(productIds, priceHierarchy);
		}
	}
}
