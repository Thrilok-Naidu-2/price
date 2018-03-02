package com.marksandspencer.processor.handler;

import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.repository.OutOfSequenceOffsetRepository;
import com.marksandspencer.processor.repository.PriceRepository;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PriceMessageUpdateHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceRepository priceRepository;

	@Autowired
	private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

    @Autowired
    private OutofSequencePriceHandler outofSequencePriceHandler;



	public void processPrice(List<Price> priceList, String topic, String offset) {
		final int priceSize = (priceList != null ? priceList.size() : 0);

		logger.info(priceSize + " prices found.");

		if (priceSize > 0) {
			logger.info( "Now attempting to save all " + priceSize + " prices found");
			int index = 1;
			for (Price price: priceList) {
				MDC.put("productID", price.getProductId());
				logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
				processLatestPrices(price, topic, offset);
				index++;
			}
		}
	}

	private void processLatestPrices(final Price newPrice, String topic, String offset) {
		try {
			final Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());

			logger.warn("ProductId out of sequence*****");
            outofSequencePriceHandler.processPrice(existingPrice, newPrice);

		} catch (Exception exception) {
			logger.error("Exception while saving or updating Price", exception);

		}
	}



}
