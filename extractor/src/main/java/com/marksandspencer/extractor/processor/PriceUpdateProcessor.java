package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;

import com.marksandspencer.extractor.component.PriceValidationHandler;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.repository.PriceDataIntegrityRepository;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
	private OutOfSequencePriceUpdateProcessor outOfSequencePriceUpdateProcessor;

	@Autowired
	private PriceDataIntegrityRepository priceDataIntegrityRepository;

	public void processPriceList(List<Price> priceList, String messageId, String idocNumber, PriceReconciliationData priceReconciliationData) {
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
				processLatestPrices(price, reconciliationData, priceReconciliationData);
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
				processLatestPrices(price, reconciliationData, null);
				index++;
			}
		}
	}

	public void processLatestPrices(final Price newPrice, ReconciliationData reconciliationData, PriceReconciliationData priceReconciliationData) {
		try {
		    if (null != priceReconciliationData) {
				priceDataIntegrityRepository.save(priceReconciliationData);
			}
			final Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
			if (priceHelper.checkPriceIsLatest(newPrice, existingPrice)) {
				Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice);
				Price mergedPrice = priceAssembler.createMergedPriceInfoList(updatedNewPrice);
				if (existingPrice == null) {
					priceRepositoryImpl.updateHierarchy(mergedPrice);
					logger.info("Price Saved Successfully");
				} else {
					updateExistingPrice(mergedPrice, existingPrice);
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

	private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice) {
		List<PriceHierarchy> priceHierarchies = priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
		if (priceHierarchies.size() > 0) {
			Price priceWithMergedDates = priceAssembler.returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, priceHierarchies.get(0));
			Price mergedPriceInfoPrice = priceAssembler.createMergedPriceInfoList(priceWithMergedDates);
			priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), priceHierarchies.get(0).getNodeId());
			priceRepositoryImpl.updateHierarchy(mergedPriceInfoPrice);
		} else {
			if (existingPrice.getCreatedTimeStamp().isAfter(updatedNewPrice.getCreatedTimeStamp())) {
				updatedNewPrice.setCreatedTimeStamp(existingPrice.getCreatedTimeStamp());
			}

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
