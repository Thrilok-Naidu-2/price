package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.response.MessageResponse;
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

	@Override
	public MessageResponse updateLabelType(final String productId, final String labelType) {
		final AdminPrice price = getAdminPriceByProductId(productId);
		if (AdminPrice.LabelType.fromValue(labelType) == null) {
			throw new IllegalArgumentException(labelType + " is not a supported label type.");
		}
		price.setLabelType(labelType);
		adminPriceRepository.save(price);
		return new MessageResponse("The label type of product with ID " + productId + " has successfully been updated to " + labelType);
	}

}
