package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.exception.PriceAlreadyExistsException;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

	public PriceServiceImpl(final PriceRepository priceRepository) {
		this.priceRepository = priceRepository;
	}

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		final Page<Price> pageProduct = priceRepository.findAll(pageable);
		final Page<PriceListing> pagePriceListing = pageProduct.map(r -> new PriceListing(r.getPricetId(), r.getPriceDescription(), r.getPriceType()));
		return pagePriceListing;
	}

	@Override
	public Price getPriceByPriceId(final String priceId) {
		return priceRepository.findByPricetId(priceId);
	}

	@Override
	public Price addPrice(final Price price) {
		if (this.existsByPriceId(price.getPricetId())) {
			throw new PriceAlreadyExistsException("The given price already exists");
		}
		save(price);
		return price;
	}

	@Override
	public Price updatePrice(final Price price) {
		if (this.existsByPriceId(price.getPricetId())) {
			price.setPricetId(this.getPriceByPriceId(price.getPricetId()).getPricetId());
			save(price);
		} else {
			throw new NoPriceFoundException("Unable to find the given Price:" + price.getPricetId());
		}
		return price;
	}

	@Override
	public boolean existsByPriceId(final String priceId) {
		return priceRepository.findByPricetId(priceId) != null && StringUtils.isNotEmpty(priceRepository.findByPricetId(priceId).getPricetId());
	}

	@Override
	public void deleteByPriceId(final String priceId) {
		priceRepository.delete(priceRepository.findByPricetId(priceId).getPricetId());
	}

	private void save(final Price price) {
		priceRepository.save(price);
    }
}
