package com.marksandspencer.processor.repository.impl;


import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.processor.domain.persistence.PriceByCurrency;
import com.marksandspencer.processor.domain.persistence.PriceInfo;
import com.marksandspencer.processor.exception.DataAccessException;
import com.marksandspencer.processor.repository.PriceRepositoryCustom;
import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import com.mongodb.DBCollection;
import com.mongodb.DBCursor;
import com.mongodb.DBObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class PriceRepositoryImpl implements PriceRepositoryCustom {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Autowired
	private MongoTemplate mongoTemplate;

	public void updateHierarchy(final Price price) {
		final BasicDBObject queryDbo = new BasicDBObject();
		queryDbo.put("_id", price.getProductId());

		final List<BasicDBObject> priceInfoDboList = new ArrayList<>();

		final BasicDBObject hierarchyDbo = new BasicDBObject();

		final List<PriceHierarchy> priceHierarchyList = price.getPriceHierarchies();

		hierarchyDbo.put("nodeId", priceHierarchyList.get(0).getNodeId());
		hierarchyDbo.put("level", priceHierarchyList.get(0).getLevel().name());
		final List<PriceInfo> priceInfoList = priceHierarchyList.get(0).getPriceInfoList();

		for (int j = 0; j < priceInfoList.size(); j++) {
			final BasicDBObject priceInfoDbo = new BasicDBObject();
			final PriceInfo priceInfo = priceInfoList.get(j);
			final List<PriceByCurrency> priceByCurrencyList = priceInfo.getPriceByCurrencyList();
			final List<BasicDBObject> priceByCurrencyDboList = new ArrayList<>();
			for (int k = 0; k < priceByCurrencyList.size(); k++) {
				final BasicDBObject priceByCurrencyDbo = new BasicDBObject();
				final PriceByCurrency priceByCurrency = priceByCurrencyList.get(k);
				priceByCurrencyDbo.put("currency", priceByCurrency.getCurrency());
				priceByCurrencyDbo.put("amount", priceByCurrency.getAmount().toString());
				priceByCurrencyDbo.put("unitQty", priceByCurrency.getUnitQty());
				priceByCurrencyDboList.add(priceByCurrencyDbo);
			}
			priceInfoDbo.put("priceByCurrencyList", priceByCurrencyDboList);
			priceInfoDbo.put("conditionType", priceInfo.getConditionType().name());
			priceInfoDbo.put("conditionTypeSap", priceInfo.getConditionTypeSap().name());
			priceInfoDbo.put("validFrom", convertLocalDateToMongoDate(priceInfo.getValidFrom()));
			priceInfoDbo.put("validTo", convertLocalDateToMongoDate(priceInfo.getValidTo()));
			priceInfoDbo.put("creationDate", convertInstantToMongoDate(priceInfo.getCreationDate()));
			priceInfoDbo.put("unitOfPrice", priceInfo.getUnitOfPrice().name());
			priceInfoDbo.put("markdownIndicator", priceInfo.isMarkdownIndicator());
			priceInfoDboList.add(priceInfoDbo);
		}

		hierarchyDbo.put("priceInfoList", priceInfoDboList);

		final BasicDBObject updateDbo = new BasicDBObject().append("$set", new BasicDBObject("createdTimeStamp", convertInstantToMongoDate(price.getCreatedTimeStamp())));
		updateDbo.append("$addToSet", new BasicDBObject("priceHierarchies", hierarchyDbo));


		try {
			DBCollection priceCollection = mongoTemplate.getCollection(collectionName);
			priceCollection.update(queryDbo, updateDbo, false, true);

            DBCursor cursor = priceCollection.find(queryDbo);
            while (cursor.hasNext()) {
                DBObject theObj = cursor.next();
                //How to get the DBObject value to ArrayList of Java Object?
                BasicDBList priceHierList = (BasicDBList) theObj.get("priceHierarchies");
                for (int i = 0; i < priceHierList.size(); i++) {
                    BasicDBObject priceHierObj = (BasicDBObject) priceHierList.get(i);
                    BasicDBList priceInfList = (BasicDBList) priceHierObj.get("priceInfoList");
                    logger.debug("Checking size now " + priceInfList.size());
                    logger.info("yaaay updated!!!!!!!");
                }
            }
		} catch (Exception exception) {
		    System.out.println(exception);
			logger.error(exception.getLocalizedMessage());
		    throw new DataAccessException("Exception while updating price", exception);
		}
	}


	public void removePriceHierarchy(final String productId, final String nodeId) {
		final BasicDBObject queryDbo = new BasicDBObject();
		queryDbo.put("_id", productId);

		final BasicDBObject hierarchyDbo = new BasicDBObject();
		hierarchyDbo.put("nodeId", nodeId);

		final BasicDBObject removeDbo = new BasicDBObject();
		removeDbo.put("$pull", new BasicDBObject("priceHierarchies", hierarchyDbo));
		try {
			DBCollection priceCollection = mongoTemplate.getCollection(collectionName);
			priceCollection.update(queryDbo, removeDbo, true, true);
		} catch (Exception exception) {
			throw new DataAccessException("Exception while removing price", exception);
		}

	}

	private Date convertLocalDateToMongoDate(final LocalDate localDate) {
		final Instant instant = localDate.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
		return convertInstantToMongoDate(instant);
	}

	private Date convertInstantToMongoDate(final Instant instant) {
		return Date.from(instant);
	}
}
