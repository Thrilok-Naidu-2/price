package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.AdminPrice;

public interface AdminPriceService {

	AdminPrice getAdminPriceByProductId(final String productId);
}
