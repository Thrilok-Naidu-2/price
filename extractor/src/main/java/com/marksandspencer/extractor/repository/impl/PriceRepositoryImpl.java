package com.marksandspencer.extractor.repository.impl;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.exception.DataAccessException;
import com.marksandspencer.extractor.repository.PriceRepositoryCustom;
import com.mongodb.BasicDBObject;
import com.mongodb.DBCollection;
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

		final BasicDBObject hierarchyDbo = new BasicDBObject();

		final List<PriceHierarchy> priceHierarchyList = price.getPriceHierarchies();

		hierarchyDbo.put("nodeId", priceHierarchyList.get(0).getNodeId());
		hierarchyDbo.put("level", priceHierarchyList.get(0).getLevel().name());
		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = priceHierarchyList.get(0).getPriceByUnitOfPriceList();

		final List<BasicDBObject> priceByUnitOfPriceDboList = new ArrayList<>();
		for (int i = 0; i < priceByUnitOfPriceList.size(); i++) {
			final BasicDBObject priceByUnitOfPriceDbo = new BasicDBObject();
			final PriceByUnitOfPrice priceByUnitOfPrice = priceByUnitOfPriceList.get(0);
			priceByUnitOfPriceDbo.put("unitOfPrice", priceByUnitOfPrice.getUnitOfPrice().name());
			priceByUnitOfPriceDbo.put("isActive", priceByUnitOfPrice.isActive());
			final List<PriceInfo> priceInfoList = priceByUnitOfPrice.getPriceInfoList();
			final List<BasicDBObject> priceInfoDboList = new ArrayList<>();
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
				priceInfoDbo.put("markdownIndicator", priceInfo.isMarkdownIndicator());
				priceInfoDbo.put("lastUpdated", convertInstantToMongoDate(priceInfo.getLastUpdated()));
				priceInfoDbo.put("messageId", priceInfo.getMessageId());
				priceInfoDboList.add(priceInfoDbo);
			}
			priceByUnitOfPriceDbo.put("priceInfoList", priceInfoDboList);
			priceByUnitOfPriceDboList.add(priceByUnitOfPriceDbo);
		}

		hierarchyDbo.put("priceByUnitOfPriceList", priceByUnitOfPriceDboList);

		final BasicDBObject updateDbo = new BasicDBObject().append("$set", new BasicDBObject("createdTimeStamp", convertInstantToMongoDate(price.getCreatedTimeStamp())));
		updateDbo.append("$addToSet", new BasicDBObject("priceHierarchies", hierarchyDbo));


		try {
			DBCollection priceCollection = mongoTemplate.getCollection(collectionName);
			priceCollection.update(queryDbo, updateDbo, false, true);
		} catch (Exception exception) {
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
