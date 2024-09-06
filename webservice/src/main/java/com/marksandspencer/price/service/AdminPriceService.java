package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.response.MessageResponse;

public interface AdminPriceService {

    AdminPrice getAdminPriceByProductId(final String productId);

    MessageResponse updateLabelType(final String productId, final String labelType);
}
