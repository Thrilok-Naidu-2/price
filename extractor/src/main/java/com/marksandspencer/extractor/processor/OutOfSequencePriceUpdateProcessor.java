package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OutOfSequencePriceUpdateProcessor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PriceRepository priceRepository;



    @Autowired
    private OutOfSequencePriceProcessor outOfSequencePriceProcessor;


    public void processOutOfSequencePrices(final Price newPrice, ReconciliationData reconciliationData) {
        try {
            logger.info("ProductId out of sequence processing*****");
            Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
            if (existingPrice != null) {
                if (!existingPrice.getCreatedTimeStamp().equals(newPrice.getCreatedTimeStamp())) {
                    outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, reconciliationData);
                    logger.info("Successfully updated out of sequence price *****");
                } else {
                    logger.warn("Skipped out of sequence processing due to unique CreatedTimeStamp!!!!!");
                }

            } else {
                logger.warn("Error getting existing price");
            }
        } catch (Exception exception) {
            logger.error("Exception while saving or updating Price", exception);

        }
    }

}
