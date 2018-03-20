package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PriceMessageUpdateHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceRepository priceRepository;

	@Autowired
	private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

	@Autowired
	private PriceRepositoryImpl priceRepositoryImpl;

	@Autowired
	private PriceHelper priceHelper;

	@Autowired
	private PriceAssembler priceAssembler;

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
			if (priceHelper.checkPriceIsLatest(newPrice)) {
				Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice);
				//logger.info("updatedPrice : " + updatedNewPrice);

				if (existingPrice == null) {
					priceRepository.save(updatedNewPrice);
					logger.info("Price Saved Successfully");
				} else {
					updateExistingPrice(updatedNewPrice, existingPrice);
				}
			} else {
				logger.warn("ProductId out of sequence*****");
                List<String> offsetList = new ArrayList<>();

                OutOfSequenceOffset outOfSequenceOffset = outOfSequenceOffsetRepository.findOne(topic);
				if(outOfSequenceOffset != null){
				    offsetList = outOfSequenceOffset.getOffset();
				    if(!offsetList.contains(offset)){
                        saveOffset(offset, offsetList, outOfSequenceOffset);
                    }

                }
                else{
                     outOfSequenceOffset = new OutOfSequenceOffset();
                     outOfSequenceOffset.setTopic(topic);
                     saveOffset(offset, offsetList, outOfSequenceOffset);
                }

				//  outofSequencePriceHandler.processPrice(existingPrice, newPrice);
			}
		} catch (Exception exception) {
			logger.error("Exception while saving or updating Price", exception);

		}
	}

    private void saveOffset(final String offset, final List<String> offsetList, final OutOfSequenceOffset outOfSequenceOffset) {
        offsetList.add(offset);
        outOfSequenceOffset.setOffset(offsetList);
        outOfSequenceOffsetRepository.save(outOfSequenceOffset);
    }

    private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice) {
		List<PriceHierarchy> priceHierarchies =  priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
		if (priceHierarchies.size() > 0) {
		    try {
                Price priceWithMergedDates = priceAssembler.returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, existingPrice);
                //logger.info("priceWithMergedDates : " + priceWithMergedDates);

                priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), priceHierarchies.get(0).getNodeId());
                priceRepositoryImpl.updateHierarchy(priceWithMergedDates);
                logger.info("Price Updated Successfully***");
            }catch (Exception e){
		        System.out.println(e);
            }

        } else {
			priceRepositoryImpl.updateHierarchy(updatedNewPrice);
            logger.info("Price Updated Successfully...");
		}
        logger.info("Price Updated Successfully");

	}

}
