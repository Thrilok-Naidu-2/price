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
		final Page<PriceListing> pagePriceListing = pageProduct.map(r -> new PriceListing(r.getPriceId(), r.getPriceDescription(), r.getPriceType()));
		return pagePriceListing;
	}

	@Override
	public Price getPriceByPriceId(final String priceId) {
		return priceRepository.findByPriceId(priceId);
	}

	@Override
	public Price addPrice(final Price price) {
		if (this.existsByPriceId(price.getPriceId())) {
			throw new PriceAlreadyExistsException("The given price already exists");
		}
		save(price);
		return price;
	}

	@Override
	public Price updatePrice(final Price price) {
		if (this.existsByPriceId(price.getPriceId())) {
			price.setPriceId(this.getPriceByPriceId(price.getPriceId()).getPriceId());
			save(price);
		} else {
			throw new NoPriceFoundException("Unable to find the given Price:" + price.getPriceId());
		}
		return price;
	}

	@Override
	public boolean existsByPriceId(final String priceId) {
		return priceRepository.findByPriceId(priceId) != null && StringUtils.isNotEmpty(priceRepository.findByPriceId(priceId).getPriceId());
	}

	@Override
	public void deleteByPriceId(final String priceId) {
		priceRepository.delete(priceRepository.findByPriceId(priceId).getPriceId());
	}

	private void save(final Price price) {
		priceRepository.save(price);
    }
}
