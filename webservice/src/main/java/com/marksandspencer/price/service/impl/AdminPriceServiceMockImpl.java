package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.AdminPriceService;
import org.springframework.stereotype.Service;

@Service
public class AdminPriceServiceMockImpl implements AdminPriceService {

	@Override
	public AdminPrice getAdminPriceByProductId(final String productId) {
		return PriceFactory.getAdminPrice();
	}
}
