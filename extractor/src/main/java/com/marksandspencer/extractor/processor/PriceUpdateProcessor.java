package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.factory.OutOfSequenceOffsetFactory;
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
public class PriceUpdateProcessor extends AbstractPriceUpdateProcessor {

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
    private OutOfSequenceOffsetFactory outOfSequenceOffsetFactory;

    public void processPrice(List<Price> priceList, String messageId, String topic, String offset, String idocNumber) {
        final int priceSize = (priceList != null ? priceList.size() : 0);

        logger.info(priceSize + " prices found.");

        if (priceSize > 0) {
            logger.info("Now attempting to save all " + priceSize + " prices found");
            int index = 1;
            for (Price price : priceList) {
                MDC.put("productID", price.getProductId());
                logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
				ReconciliationData reconciliationData = createReconciliationData(price, messageId, idocNumber);
				processLatestPrices(price, reconciliationData, topic, offset);
                index++;
            }
        }
    }

	protected void processLatestPrices(final Price newPrice, ReconciliationData reconciliationData, String topic, String offset) {
        try {
            final Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
            if (priceHelper.checkPriceIsLatest(newPrice, existingPrice)) {
                Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice);
                Price mergedPrice =  priceAssembler.createMergedPriceInfoList(updatedNewPrice);
                if (existingPrice == null) {

                    priceRepositoryImpl.updateHierarchy(mergedPrice);
                    logger.info("Price Saved Successfully");
                } else {
                    updateExistingPrice(mergedPrice, existingPrice, reconciliationData);
                }
            } else {
                logger.warn("ProductId out of sequence*****");
                saveOrUpdateOutOfSequenceOffset(topic, offset);

            }
        } catch (Exception exception) {
            logger.error("Exception while saving or updating Price", exception);

        }
    }

    private void saveOrUpdateOutOfSequenceOffset(final String topic, final String offset) {
        OutOfSequenceOffset outOfSequenceOffset = outOfSequenceOffsetFactory.getOutOfSequenceOffset(topic);
        if (outOfSequenceOffset != null) {
            final List<String> offsetList = outOfSequenceOffset.getOffset();
            if (!offsetList.contains(offset)) {
                saveOffset(offset, offsetList, outOfSequenceOffset);
            }

        } else {
            outOfSequenceOffset = new OutOfSequenceOffset();
            outOfSequenceOffset.setTopic(topic);
            saveOffset(offset, new ArrayList<>(), outOfSequenceOffset);
        }
    }

    private void saveOffset(final String offset, final List<String> offsetList, final OutOfSequenceOffset outOfSequenceOffset) {
        offsetList.add(offset);
        outOfSequenceOffset.setOffset(offsetList);
        outOfSequenceOffsetRepository.save(outOfSequenceOffset);
    }

    private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice, final ReconciliationData reconciliationData) {
        List<PriceHierarchy> priceHierarchies = priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
        if (priceHierarchies.size() > 0) {
            Price priceWithMergedDates = priceAssembler.returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, priceHierarchies.get(0), reconciliationData);
            //logger.info("priceWithMergedDates : " + priceWithMergedDates);
            Price mergedPriceInfoPrice = priceAssembler.createMergedPriceInfoList(priceWithMergedDates);
            priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), priceHierarchies.get(0).getNodeId());
            priceRepositoryImpl.updateHierarchy(mergedPriceInfoPrice);
        } else {
            priceRepositoryImpl.updateHierarchy(updatedNewPrice);
        }
        logger.info("Price Updated Successfully");
    }

	private ReconciliationData createReconciliationData(final Price newPrice, String messageId, String iDocNumber) {
		ReconciliationData reconciliationData = new ReconciliationData();
		reconciliationData.setMessageId(messageId);
		reconciliationData.setIdocNumber(iDocNumber);
		reconciliationData.setLastUpdated(newPrice.getCreatedTimeStamp());
		return reconciliationData;
	}
}
