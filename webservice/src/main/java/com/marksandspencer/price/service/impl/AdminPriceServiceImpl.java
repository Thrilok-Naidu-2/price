package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.AdminPriceService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AdminPriceServiceImpl implements AdminPriceService {

	private final PriceRepository priceRepository;

	@Override
	public AdminPrice getAdminPriceByProductId(final String productId) {
		final Price price = getPriceByProductId(productId);
		final AdminPrice adminPrice = price.getAdminPrice();
		if (adminPrice == null) {
			throw new NoPriceFoundException("Admin price for product with ID " + productId + " could not be found.");
		}
		return adminPrice;
	}

	public AdminPriceServiceImpl(final PriceRepository priceRepository) {
		this.priceRepository = priceRepository;
	}

	@Override
	public MessageResponse updateLabelType(final String productId, final String labelType) {
		final Instant updateTime = Instant.now();
		final Price price = getPriceByProductId(productId);
		initializeAdminPriceToPrice(price);
		AdminPrice adminPrice = price.getAdminPrice();
		if (AdminPrice.LabelType.fromValue(labelType) == null) {
			throw new IllegalArgumentException(labelType + " is not a supported label type.");
		}
		adminPrice.setLabelType(labelType);
		price.setAdminPrice(adminPrice);
		updateLastUpdatedTime(price, updateTime);
		priceRepository.save(price);
		return new MessageResponse("The label type of product with ID " + productId + " has successfully been updated to " + labelType);
	}

	private void updateLastUpdatedTime(Price price, final Instant updateTime) {
		price.getPriceHierarchies().stream()
				.map(PriceHierarchy::getPriceByUnitOfPriceList)
				.flatMap(List::stream)
				.map(PriceByUnitOfPrice::getPriceInfoList).flatMap(List::stream)
				.forEach(priceInfo -> priceInfo.setLastUpdated(updateTime) );
	}

	private Price getPriceByProductId(final String productId) {
		final Price price = priceRepository.findByProductId(productId);
		if (price == null) {
			throw new NoPriceFoundException("Product with id " + productId + " could not be found.");
		}
		return price;
	}

	private void initializeAdminPriceToPrice(final Price price) {
		AdminPrice adminPrice = price.getAdminPrice();
		if (adminPrice == null) {
			adminPrice = new AdminPrice();
			price.setAdminPrice(adminPrice);
		}
	}

}
