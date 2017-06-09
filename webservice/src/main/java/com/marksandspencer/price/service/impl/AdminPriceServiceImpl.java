package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.AdminPriceRepository;
import com.marksandspencer.price.service.AdminPriceService;
import org.springframework.stereotype.Service;

@Service
public class AdminPriceServiceImpl implements AdminPriceService {

	private final AdminPriceRepository adminPriceRepository;

	public AdminPriceServiceImpl(final AdminPriceRepository adminPriceRepository) {
		this.adminPriceRepository = adminPriceRepository;
	}

	@Override
	public AdminPrice getAdminPriceByProductId(final String productId) {
		final AdminPrice price = adminPriceRepository.findByProductId(productId);
		if (price == null) {
			throw new NoPriceFoundException("Product with id " + productId + " could not be found.");
		}
		return price;
	}
}
