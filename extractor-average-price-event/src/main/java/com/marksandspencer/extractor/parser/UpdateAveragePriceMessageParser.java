package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.service.PriceServiceImpl;
import com.marksandspencer.extractorevents.parser.MessageParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;



@Component
public class UpdateAveragePriceMessageParser implements MessageParser<AveragePriceUpdateEventMessage> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PriceServiceImpl prirceServiceImpl;

    public UpdateAveragePriceMessageParser(String priceCollectionName, PriceServiceImpl prirceServiceImpl) {
        this.prirceServiceImpl = prirceServiceImpl;
    }


    @Override
    public void parseAndSaveEventMessage(AveragePriceUpdateEventMessage adminPriceLabelUpdateEventMessage) {
        logger.info("Parsing message with eventId: " + adminPriceLabelUpdateEventMessage.getEventId());
        adminPriceLabelUpdateEventMessage.getEventMessages().forEach(eventMessage -> updatePriceRepo(adminPriceLabelUpdateEventMessage.getEventTime(), eventMessage));

    }


    public void updatePriceRepo(Instant eventTime, EventMessage eventMessage) {

        Price price =  prirceServiceImpl.getPrice(eventMessage.getProductId());
        //price.getPriceHierarchies().forEach(priceHierarchy -> updatePriceHierarchy(priceHierarchy));

        //Parse Logic has to be implemented

        logger.info("***********Price Update *********: {}", price.getProductId() );
    }

}