package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.mapper.objects.Price;

import java.time.LocalDate;
import java.util.List;

public interface WholesalePriceService {

    Price getWholesalePrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate);

    List<Price> getWholesalePrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate);
}
