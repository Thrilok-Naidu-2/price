package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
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
    private OutOfSequenceOffsetFactory outOfSequenceOffsetFactory;

    private OutOfSequenceOffset outOfSequenceOffset;

    public void processPrice(List<Price> priceList, String messageId, String topic, String offset) {
        final int priceSize = (priceList != null ? priceList.size() : 0);

        logger.info(priceSize + " prices found.");

        if (priceSize > 0) {
            logger.info("Now attempting to save all " + priceSize + " prices found");
            int index = 1;
            setOutOfSequenceOffset(topic);
            for (Price price : priceList) {
                MDC.put("productID", price.getProductId());
                logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
                processLatestPrices(price, messageId, topic, offset);
                index++;
            }
        }
    }

    private void processLatestPrices(final Price newPrice, String messageId, String topic, String offset) {
        try {
            final Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
            if (priceHelper.checkPriceIsLatest(newPrice, existingPrice)) {
                Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice, messageId);
                //logger.info("updatedPrice : " + updatedNewPrice);

                if (existingPrice == null) {
                    priceRepository.save(updatedNewPrice);
                    logger.info("Price Saved Successfully");
                } else {
                    updateExistingPrice(updatedNewPrice, existingPrice, messageId);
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

    public void setOutOfSequenceOffset(final String topic) {
        outOfSequenceOffset = outOfSequenceOffsetFactory.getOutOfSequenceOffset(topic);
        if (outOfSequenceOffset == null) {
            final OutOfSequenceOffset newOutOfSequenceOffset = new OutOfSequenceOffset();
            newOutOfSequenceOffset.setOffset(new ArrayList<>());
            outOfSequenceOffset = newOutOfSequenceOffset;
        }
    }

    private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice, String messageId) {
        List<PriceHierarchy> priceHierarchies = priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
        if (priceHierarchies.size() > 0) {
            Price priceWithMergedDates = priceAssembler.returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, existingPrice, messageId);
            //logger.info("priceWithMergedDates : " + priceWithMergedDates);

            priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), priceHierarchies.get(0).getNodeId());
            priceRepositoryImpl.updateHierarchy(priceWithMergedDates);
        } else {
            priceRepositoryImpl.updateHierarchy(updatedNewPrice);
        }
        logger.info("Price Updated Successfully");
    }
}
