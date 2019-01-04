package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.KafkaCaller;
import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHandler;
import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHubHandler;
import com.marksandspencer.price.repository.AdminPriceRepositoryImpl;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.AdminPriceService;
import com.mongodb.BasicDBObject;
import com.mongodb.DBCollection;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AdminPriceServiceImpl implements AdminPriceService {

	private final PriceRepository priceRepository;

	private final AdminPriceRepositoryImpl adminPriceRepositoryImpl;

	private final AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler;

	private final AdminPriceLabelUpdateEventHubHandler adminPriceLabelUpdateEventHubHandler;

	@Value("#{applicationConfig.isSendAdminPriceLabelChangeEvent()}")
	private boolean sendAdminPriceLabelUpdateEvent;

	@Value("${eventhub.sendAdminPriceLabelUpdateEvent}")
	private boolean sendAdminPriceLabelUpdateEventHub;

	@Override
	public AdminPrice getAdminPriceByProductId(final String productId) {
		final Price price = getPriceByProductId(productId);
		final AdminPrice adminPrice = price.getAdminPrice();
		if (adminPrice == null) {
			throw new NoPriceFoundException("Admin price for product with ID " + productId + " could not be found.");
		}
		return adminPrice;
	}

	public AdminPriceServiceImpl(final PriceRepository priceRepository, final AdminPriceRepositoryImpl adminPriceRepositoryImpl, final AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler, final AdminPriceLabelUpdateEventHubHandler adminPriceLabelUpdateEventHubHandler) {
		this.priceRepository = priceRepository;
		this.adminPriceRepositoryImpl = adminPriceRepositoryImpl;
		this.adminPriceLabelUpdateEventHandler = adminPriceLabelUpdateEventHandler;
		this.adminPriceLabelUpdateEventHubHandler = adminPriceLabelUpdateEventHubHandler;
	}

	@Override
	public MessageResponse updateLabelType(final String productId, final String labelType) {
		//final RetailPrice price = getPriceByProductId(productId);
		//initializeAdminPriceToPrice(price);
		//AdminPrice adminPrice = price.getAdminPrice();
		List<ProductAdminPriceLabel> productAdminPriceLabelList = createProductAdminPriceLabelList(productId, labelType);
		if (AdminPrice.LabelType.fromValue(labelType) == null) {
			throw new IllegalArgumentException(labelType + " is not a supported label type.");
		}
		if (sendAdminPriceLabelUpdateEvent) {
			KafkaCaller kafkaCaller = new KafkaCaller(productAdminPriceLabelList, adminPriceLabelUpdateEventHandler);
			ExecutorService executor = Executors.newSingleThreadExecutor();
			executor.submit(kafkaCaller);
		}
//		adminPrice.setLabelType(labelType);
//		adminPrice.setLastUpdatedTimeStamp(Instant.now());
//		price.setAdminPrice(adminPrice);

		if (sendAdminPriceLabelUpdateEventHub) {
			adminPriceLabelUpdateEventHubHandler.process(productId, productAdminPriceLabelList);
		}
		adminPriceRepositoryImpl.updateAdminPrice(productId, labelType);
		//priceRepository.save(price);
		return new MessageResponse("The label type of product with ID " + productId + " has successfully been updated to " + labelType);
	}

	public List<ProductAdminPriceLabel> createProductAdminPriceLabelList(final String productId, final String labelType) {
		ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);

		List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
		productAdminPriceLabelList.add(productAdminPriceLabel);
		return productAdminPriceLabelList;
	}




	private RetailPrice getPriceByProductId(final String productId) {
		final RetailPrice price = priceRepository.findByProductId(productId);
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
