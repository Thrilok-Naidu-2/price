package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.AdminPriceLabelUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.AdminPrice;
import com.marksandspencer.extractorevents.parser.MessageParser;
import com.mongodb.BasicDBObject;
import com.mongodb.client.MongoCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;



@Component
public class UpdateEventMessageParser implements MessageParser<AdminPriceLabelUpdateEventMessage> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String NODE_ID_NA = "NA";

    @Value("${spring.data.mongodb.collectionName}")
    private String priceCollectionName;


    @Autowired
    private MongoTemplate mongoTemplate;

    public UpdateEventMessageParser(String priceCollectionName, MongoTemplate mongoTemplate) {
        this.priceCollectionName = priceCollectionName;
        this.mongoTemplate = mongoTemplate;
    }


    @Override
    public void parseAndSaveEventMessage(AdminPriceLabelUpdateEventMessage adminPriceLabelUpdateEventMessage) {
        logger.info("Parsing message with eventId: " + adminPriceLabelUpdateEventMessage.getEventId());
        adminPriceLabelUpdateEventMessage.getEventMessages().forEach(eventMessage -> updatePriceRepo(adminPriceLabelUpdateEventMessage.getEventTime(), eventMessage));

    }


    public void updatePriceRepo(Instant eventTime, EventMessage eventMessage) {

        MongoCollection priceCollection = mongoTemplate.getCollection(priceCollectionName);

        final BasicDBObject queryDbo = new BasicDBObject();
        queryDbo.append("_id", eventMessage.getProductId());

        final BasicDBObject adminDbo = new BasicDBObject();
        final BasicDBObject adminRootDbo = new BasicDBObject();
        final BasicDBObject adminUpdateDbo = new BasicDBObject();

        if (AdminPrice.LabelType.fromValue(eventMessage.getLabelType()) == null) {
            throw new IllegalArgumentException(eventMessage.getLabelType() + " is not a supported label type.");
        }
        MDC.put("productId", eventMessage.getProductId());
        MDC.put("labelType", eventMessage.getLabelType());

        adminDbo.put("labelType", eventMessage.getLabelType());
        adminDbo.put("lastUpdatedTimeStamp", Date.from(eventTime));
        adminRootDbo.put("adminPrice", adminDbo);
        adminRootDbo.put("createdTimeStamp", Date.from(Instant.now()));
        adminRootDbo.put("lastUpdatedNodeId", NODE_ID_NA);
        adminUpdateDbo.append("$set", adminRootDbo);
        logger.info("Updated price admin from event message : " +   eventMessage.getProductId() );
        priceCollection.updateOne(queryDbo, adminUpdateDbo);
        //priceCollection.update(queryDbo, adminUpdateDbo);

    }

}