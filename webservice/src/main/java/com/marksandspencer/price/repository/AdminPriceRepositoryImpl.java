package com.marksandspencer.price.repository;

import com.marksandspencer.price.exception.DataAccessException;
import com.mongodb.BasicDBObject;
import com.mongodb.client.MongoCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;

@Component
public class AdminPriceRepositoryImpl implements AdminPriceRepository {

    private final MongoTemplate mongoTemplate;

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    private static final String NODE_ID_NA = "NA";

    @Autowired
    public AdminPriceRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public void updateAdminPrice(String productId, String labelType) {
        try {

            MongoCollection<?> priceCollection =  mongoTemplate.getCollection(collectionName);

            final BasicDBObject queryDbo = new BasicDBObject();
            queryDbo.append("_id", productId);

            final BasicDBObject adminDbo = new BasicDBObject();
            final BasicDBObject adminRootDbo = new BasicDBObject();
            final BasicDBObject adminUpdateDbo = new BasicDBObject();
            Date lastUpdated = java.util.Date.from(Instant.now());
            adminDbo.put("labelType", labelType);
            adminDbo.put("lastUpdatedTimeStamp", lastUpdated);
            adminRootDbo.put("adminPrice", adminDbo);
            adminRootDbo.put("createdTimeStamp", lastUpdated);
            adminRootDbo.put("lastUpdatedNodeId", NODE_ID_NA);
            adminUpdateDbo.append("$set", adminRootDbo);
            priceCollection.updateOne(queryDbo, adminUpdateDbo);


        } catch (Exception exception) {
            throw new DataAccessException("Exception while updating price", exception);
        }

    }
}
