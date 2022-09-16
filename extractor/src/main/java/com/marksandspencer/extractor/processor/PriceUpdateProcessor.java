package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceConstants;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.component.PriceValidationHandler;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class PriceUpdateProcessor {

	private static final String NON_CONTIGUOUS_PRICES_FOUND_MESSAGE = " Non Contiguous prices updated in db ";

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${shouldProcessOutOfSequencePrices}")
	private boolean shouldProcessOutOfSequencePrices;

	@Value("${event.topic:}")
	private String eventTopicName;

	@Value("${isEventsEnabledForCandh}")
	private boolean isEventsEnabledForCandh;

	@Autowired
	private PriceValidationHandler priceValidationHandler;

	@Autowired
	private PriceRepository priceRepository;

	@Autowired
	private PriceHelper priceHelper;

	@Autowired
	private PriceAssembler priceAssembler;

	@Autowired
	private PriceRepositoryImpl priceRepositoryImpl;

	@Autowired
	private PriceEventProcessor priceEventProcessor;

	@Autowired
	private OutOfSequencePriceUpdateProcessor outOfSequencePriceUpdateProcessor;

	public void processPriceList(List<Price> priceList, String messageId, String idocNumber) {
		final int priceSize = (priceList != null ? priceList.size() : 0);

		logger.info(priceSize + " prices found.");

		if (priceSize > 0) {
			logger.info("Now attempting to save all " + priceSize + " prices found");
			int index = 1;
			for (Price price : priceList) {
				MDC.put("productID", price.getProductId());
				logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
				priceValidationHandler.validatePrices(price);
				ReconciliationData reconciliationData = createReconciliationData(price, messageId, idocNumber);
				processLatestPrices(price, reconciliationData);
				index++;
			}
		}
	}

	private ReconciliationData createReconciliationData(final Price newPrice, String messageId, String iDocNumber) {
		ReconciliationData reconciliationData = new ReconciliationData();
		reconciliationData.setMessageId(messageId);
		reconciliationData.setIdocNumber(iDocNumber);
		reconciliationData.setLastUpdated(newPrice.getCreatedTimeStamp());
		return reconciliationData;
	}

	public void processPrice(List<Price> priceList, String messageId, String idocNumber) {
		final int priceSize = (priceList != null ? priceList.size() : 0);

		logger.info(priceSize + " prices found.");

		if (priceSize > 0) {
			logger.info("Now attempting to save all " + priceSize + " prices found");
			int index = 1;
			for (Price price : priceList) {
				MDC.put("productID", price.getProductId());
				logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
				ReconciliationData reconciliationData = createReconciliationData(price, messageId, idocNumber);
				processLatestPrices(price, reconciliationData);
				index++;
			}
		}
	}

	public void processLatestPrices(final Price newPrice, ReconciliationData reconciliationData) {
		try {
			final Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
			if (priceHelper.checkPriceIsLatest(newPrice, existingPrice)) {
				Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice);
				Price mergedPrice = priceAssembler.createMergedPriceInfoList(updatedNewPrice, newPrice.getPriceHierarchies().get(0).getNodeId());
				if (existingPrice == null) {
					logger.debug("Invoking updateHierarchy for a new article");
					priceRepositoryImpl.updateHierarchy(mergedPrice);
					logger.info("Price Saved Successfully");
				} else {
					updateExistingPrice(mergedPrice, existingPrice);
				}
				if (StringUtils.isNotBlank(this.eventTopicName) && shouldGenerateEvent(newPrice)) {
					this.priceEventProcessor.publishEvent(newPrice.getProductId());
				}
			} else {
				logger.warn("ProductId out of sequence*****");
				if (shouldProcessOutOfSequencePrices) {
					outOfSequencePriceUpdateProcessor.processOutOfSequencePrices(newPrice, reconciliationData);
				} else {
					logger.warn("ProductId out of sequence processing is switched off!!!");
				}

			}

		} catch (Exception exception) {
			logger.error("Exception while saving or updating Price", exception);

		}
	}

	private boolean shouldGenerateEvent(Price price){
		if(price.getAssortmentListType().equals(PriceEnums.AssortmentListType.ClothingAndHome)){
			return isEventsEnabledForCandh;
		}
		return true;
	}


	private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice) {
		List<PriceHierarchy> priceHierarchies = priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
		if (existingPrice.getCreatedTimeStamp().isAfter(updatedNewPrice.getCreatedTimeStamp())) {
			updatedNewPrice.setCreatedTimeStamp(existingPrice.getCreatedTimeStamp());
		}
		if (priceHierarchies.size() > 0) {
			Price priceWithMergedDates = priceAssembler.returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, priceHierarchies.get(0), existingPrice.getCreatedTimeStamp());
			String updatedNode = priceHierarchies.get(0).getNodeId();
			Price mergedPriceInfoPrice = priceAssembler.createMergedPriceInfoList(priceWithMergedDates, updatedNode);
//			priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), updatedNode);
//			priceRepositoryImpl.updateHierarchy(mergedPriceInfoPrice);
			logger.debug("Invoking updateExistingHieararchy");
			priceRepositoryImpl.updateExistingHierarchy(mergedPriceInfoPrice);
		} else {
			logger.debug("Invoking updateHieararchy");
			priceRepositoryImpl.updateHierarchy(updatedNewPrice);
		}
		checkForNonContiguousDates(updatedNewPrice);
		logger.info("Price Updated Successfully");
	}

	private void checkForNonContiguousDates(Price updatedNewPrice) {
		final List<PriceInfo> updatedVkpoPriceInfoList = updatedNewPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVkp0PriceInfoList();
		for (int i = 0; i < updatedVkpoPriceInfoList.size() - 1; i++) {
			PriceInfo pastPriceInfo = updatedVkpoPriceInfoList.get(i);
			PriceInfo priceInfo = updatedVkpoPriceInfoList.get(i + 1);
			if (!pastPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS).equals(priceInfo.getValidFrom())) {
				logger.info("Non Contiguous prices updated in db");
				priceHelper.logErrorMessage(NON_CONTIGUOUS_PRICES_FOUND_MESSAGE, pastPriceInfo, priceInfo);
			}
		}

	}

}
