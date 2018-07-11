package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.component.PriceValidationHandler;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public abstract class AbstractPriceUpdateProcessor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceValidationHandler priceValidationHandler;

	public void processPriceList(List<Price> priceList, String messageId, String topic, String offset, String idocNumber) {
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
				processLatestPrices(price, reconciliationData, topic, offset);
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

	abstract void processLatestPrices(final Price newPrice, ReconciliationData reconciliationData, String topic, String offset);

}
