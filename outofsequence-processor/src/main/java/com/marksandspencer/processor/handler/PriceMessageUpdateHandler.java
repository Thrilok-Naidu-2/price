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

    /*Modified for out of sequence processing */

    @Autowired
	private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

    @Autowired
    private OutOfSequencePriceHandler outOfSequencePriceHandler;



	public void processPrice(List<Price> priceList, String messageId, String topic, String offset) {
		final int priceSize = (priceList != null ? priceList.size() : 0);

		logger.info(priceSize + " prices found.");

		if (priceSize > 0) {
			logger.info( "Now attempting to save all " + priceSize + " prices found");
			int index = 1;
			for (Price price: priceList) {
				MDC.put("productID", price.getProductId());
				logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
                processLatestPrices(price, messageId, topic, offset);
                index++;
			}
		}
	}

	/*Modified for out of sequence processing */

    private void processLatestPrices(final Price newPrice, String messageId, String topic, String offset) {
		try {
            logger.info("ProductId out of sequence processing*****");
            Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
            if (existingPrice != null) {
                if (!existingPrice.getCreatedTimeStamp().equals(newPrice.getCreatedTimeStamp())) {
                  //  final Price existingPriceForHierarchy = priceRepository.findByProductIdAndHierarchyType(newPrice.getProductId(), newPrice.getPriceHierarchies().get(0).getNodeId());

                    outOfSequencePriceHandler.processPrice(existingPrice, newPrice, messageId);
                }
            } else {
                logger.warn("Error getting existing price");
            }
		} catch (Exception exception) {
			logger.error("Exception while saving or updating Price", exception);
		}
	}



}
