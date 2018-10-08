package com.marksandspencer.extractor.repository.impl;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.exception.DataAccessException;
import com.marksandspencer.extractor.repository.PriceRepositoryCustom;
import com.mongodb.BasicDBObject;
import com.mongodb.DBCollection;
import com.mongodb.DuplicateKeyException;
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
		if (priceHierarchyList.get(0).getLevel() == PriceEnums.Level.STORE) {
			hierarchyDbo.put("sapSiteCode", priceHierarchyList.get(0).getSapSiteCode());
		}
		hierarchyDbo.put("lastUpdated", convertInstantToMongoDate(priceHierarchyList.get(0).getLastUpdated()));

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = priceHierarchyList.get(0).getPriceByUnitOfPriceList();

		final List<BasicDBObject> priceByUnitOfPriceDboList = new ArrayList<>();
		for (final PriceByUnitOfPrice priceByUnitOfPrice : priceByUnitOfPriceList) {
			final BasicDBObject priceByUnitOfPriceDbo = new BasicDBObject();
			priceByUnitOfPriceDbo.put("unitOfPrice", priceByUnitOfPrice.getUnitOfPrice().name());
			priceByUnitOfPriceDbo.put("active", priceByUnitOfPrice.isActive());
			final List<PriceByCurrency> priceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency();
			final List<BasicDBObject> priceByCurrencyDboList = new ArrayList<>();
			for (final PriceByCurrency priceByCurrency : priceByCurrencyList) {
				final BasicDBObject priceByCurrencyDbo = new BasicDBObject();
				final List<BasicDBObject> vkp0PriceInfoDboList = createPriceInfoDbo(priceByCurrency, priceByCurrency.getVkp0PriceInfoList());
				final List<BasicDBObject> vka0PriceInfoDboList = createPriceInfoDbo(priceByCurrency, priceByCurrency.getVka0PriceInfoList());

				List<BasicDBObject> mergedPriceInfoDboList = createPriceInfoDbo(priceByCurrency, priceByCurrency.getMergedPriceInfoList());

				priceByCurrencyDbo.put("currency", priceByCurrency.getCurrency());
				priceByCurrencyDbo.put("vkp0PriceInfoList", vkp0PriceInfoDboList);
				priceByCurrencyDbo.put("vka0PriceInfoList", vka0PriceInfoDboList);
				priceByCurrencyDbo.put("mergedPriceInfoList", mergedPriceInfoDboList);
				priceByCurrencyDboList.add(priceByCurrencyDbo);
			}
			priceByUnitOfPriceDbo.put("priceByCurrency", priceByCurrencyDboList);
			priceByUnitOfPriceDboList.add(priceByUnitOfPriceDbo);
		}

		hierarchyDbo.put("priceByUnitOfPriceList", priceByUnitOfPriceDboList);

		final BasicDBObject updateDbo = new BasicDBObject()
				.append("$set", new BasicDBObject("_id", price.getProductId()))
				.append("$set", new BasicDBObject("createdTimeStamp", convertInstantToMongoDate(price.getCreatedTimeStamp())));
		updateDbo.append("$addToSet", new BasicDBObject("priceHierarchies", hierarchyDbo));


		try {
			DBCollection priceCollection = mongoTemplate.getCollection(collectionName);
			priceCollection.update(queryDbo, updateDbo, true, false);
		} catch (DuplicateKeyException exception) {
			// seems there is an occasional issue when first trying to insert to the collection,
			// so catching and manually inserting just in case.
			DBCollection priceCollection = mongoTemplate.getCollection(collectionName);
			priceCollection.update(queryDbo, updateDbo, false, false);
		} catch (Exception exception) {
			throw new DataAccessException("Exception while updating price", exception);
		}
	}

	private List<BasicDBObject> createPriceInfoDbo(final PriceByCurrency priceByCurrency, List<PriceInfo> priceInfoList) {
		final List<BasicDBObject> priceInfoDboList = new ArrayList<>();
		for (final PriceInfo priceInfo : priceInfoList) {
			final BasicDBObject priceInfoDbo = new BasicDBObject();
			priceInfoDbo.put("amount", priceInfo.getAmount().toString());
			priceInfoDbo.put("conditionType", priceInfo.getConditionType().name());
			priceInfoDbo.put("conditionTypeSap", priceInfo.getConditionTypeSap().name());
			priceInfoDbo.put("validFrom", convertLocalDateToMongoDate(priceInfo.getValidFrom()));
			priceInfoDbo.put("validTo", convertLocalDateToMongoDate(priceInfo.getValidTo()));
			priceInfoDbo.put("markdownIndicator", priceInfo.isMarkdownIndicator());
			priceInfoDbo.put("reconciliationData", createReconcilationDataDbo(priceInfo));

			priceInfoDbo.put("unitQty", priceInfo.getUnitQty());
			priceInfoDboList.add(priceInfoDbo);
		}
		return priceInfoDboList;
	}


	private BasicDBObject createReconcilationDataDbo(final PriceInfo priceInfo) {
		final BasicDBObject reconciliationDbo = new BasicDBObject();
		reconciliationDbo.put("lastUpdated", convertInstantToMongoDate(priceInfo.getReconciliationData().getLastUpdated()));
		reconciliationDbo.put("messageId", priceInfo.getReconciliationData().getMessageId());
		reconciliationDbo.put("idocNumber", priceInfo.getReconciliationData().getIdocNumber());
		return reconciliationDbo;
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
