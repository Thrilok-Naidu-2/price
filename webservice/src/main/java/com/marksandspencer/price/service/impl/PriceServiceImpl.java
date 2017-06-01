package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.exception.PriceAlreadyExistsException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

	public PriceServiceImpl(final PriceRepository priceRepository) {
		this.priceRepository = priceRepository;
	}

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		final Page<Price> pagePrice = priceRepository.findAll(pageable);
		final Page<PriceListing> pagePriceListing = pagePrice.map(r -> new PriceListing(r.getArticleNo(), r.getPriceDescription(), r.getPriceType()));
		return pagePriceListing;
	}

	@Override
	public Price getPriceByArticleNo(final String articleNo) {
		return priceRepository.findByArticleNo(articleNo);
	}

	@Override
	public Price addPrice(final Price price) {
		if (this.existsByArticleNo(price.getArticleNo())) {
			throw new PriceAlreadyExistsException("The given price already exists");
		}
		save(price);
		return price;
	}

	@Override
	public Price updatePrice(final Price price) {
		if (this.existsByArticleNo(price.getArticleNo())) {
			price.setArticleNo(this.getPriceByArticleNo(price.getArticleNo()).getArticleNo());
			save(price);
		} else {
			throw new NoPriceFoundException("Unable to find the given Price:" + price.getArticleNo());
		}
		return price;
	}

	@Override
	public boolean existsByArticleNo(final String articleNo) {
		return priceRepository.findByArticleNo(articleNo) != null && StringUtils.isNotEmpty(priceRepository.findByArticleNo(articleNo).getArticleNo());
	}

	@Override
	public void deleteByArticleNo(final String priceId) {
		priceRepository.delete(priceRepository.findByArticleNo(priceId).getArticleNo());
	}

	private void save(final Price price) {
		priceRepository.save(price);
    }

	@Override
	public Price getPriceByArticleNoAndPriceHierarchy(final String articleNo, final String priceHierarchy) {
		return PriceFactory.getPrice();
	}

	@Override
	public Price getPriceByArticleNoAndStartDateAndEndateAndPriceHierarchy(final String articleNo, final String priceHierarchy, final String startDate, final String endDate) {
		return PriceFactory.getPrice();
	}
}
