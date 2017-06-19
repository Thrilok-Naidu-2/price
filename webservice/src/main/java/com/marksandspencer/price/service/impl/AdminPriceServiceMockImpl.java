package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.AdminPriceService;
import org.springframework.stereotype.Service;

@Service
public class AdminPriceServiceMockImpl implements AdminPriceService {

	@Override
	public AdminPrice getAdminPriceByProductId(final String productId) {
		return PriceFactory.getAdminPrice();
	}

	@Override
	public MessageResponse updateLabelType(final String productId, final String labelType) {
		return new MessageResponse("The label type of product with ID " + productId + " has successfully been updated to " + labelType);
	}
}
