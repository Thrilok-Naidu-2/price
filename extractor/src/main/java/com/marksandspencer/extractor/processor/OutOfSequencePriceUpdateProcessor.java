package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OutOfSequencePriceUpdateProcessor extends AbstractPriceUpdateProcessor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceRepository priceRepository;

    /*Modified for out of sequence processing */

	@Autowired
	private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

	@Autowired
	private OutOfSequencePriceProcessor outOfSequencePriceHandler;

	/*Modified for out of sequence processing */

	protected void processLatestPrices(final Price newPrice, ReconciliationData reconciliationData, String topic, String offset) {
		try {
			logger.info("ProductId out of sequence processing*****");
			Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
			if (existingPrice != null) {
				if (!existingPrice.getCreatedTimeStamp().equals(newPrice.getCreatedTimeStamp())) {
					//  final Price existingPriceForHierarchy = priceRepository.findByProductIdAndHierarchyType(newPrice.getProductId(), newPrice.getPriceHierarchies().get(0).getNodeId());

					outOfSequencePriceHandler.processPrice(existingPrice, newPrice);
				}
			} else {
				logger.warn("Error getting existing price");
			}
		} catch (Exception exception) {
			logger.error("Exception while saving or updating Price", exception);
			throw exception;
		}
	}

}
