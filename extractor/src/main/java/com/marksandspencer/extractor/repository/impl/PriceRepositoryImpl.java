package com.marksandspencer.extractor.repository.impl;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.marksandspencer.extractor.adapter.BigDecimalAdapter;
import com.marksandspencer.extractor.adapter.InstantAdapter;
import com.marksandspencer.extractor.adapter.LocalDateAdapter;
import com.marksandspencer.extractor.domain.persistence.Price;

import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import com.marksandspencer.extractor.exception.DataAccessException;
import com.marksandspencer.extractor.factory.PriceInfoFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.PriceRepositoryCustom;
import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import com.mongodb.DuplicateKeyException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.result.UpdateResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;


import java.math.BigDecimal;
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

	@Autowired
	private PriceRepository priceRepository;

	final UpdateOptions upsertUpdateOptions = new UpdateOptions().upsert(true);

	public void updateHierarchy(final Price price) {

		final BasicDBObject queryDbo = mapPriceToDbobject(getBasicPriceQueryPojo(price.getProductId()));
		final List<PriceHierarchy> priceHierarchyList = price.getPriceHierarchies();
		String nodeId =  priceHierarchyList.get(0).getNodeId();
		final BasicDBObject hierarchyDbo = mapPriceHierarchyToDbobject(getHierarchyPriceQueryPojo(priceHierarchyList));
		final BasicDBObject createdTimestampDbo = mapPriceToDbobject(getCreatedTimeStampPriceQueryPojo(price.getCreatedTimeStamp(), price.getAssortmentListType(), nodeId));

		final BasicDBObject updateDbo = new BasicDBObject()
				 .append("$set", queryDbo)
				 .append("$set", createdTimestampDbo);
		updateDbo.append("$addToSet", new BasicDBObject("priceHierarchies", hierarchyDbo));



		try {
			MongoCollection priceCollection =  mongoTemplate.getCollection(collectionName);
			UpdateResult updateResult = priceCollection.updateOne(queryDbo, updateDbo, upsertUpdateOptions);
			logger.debug("UpdateResult : " + updateResult);
			//	priceCollection.update(queryDbo, updateDbo, true, false);

		} catch (DuplicateKeyException exception) {
			// seems there is an occasional issue when first trying to insert to the collection,
			// so catching and manually inserting just in case.
			MongoCollection priceCollection =  mongoTemplate.getCollection(collectionName);
			UpdateResult updateResult = priceCollection.updateOne(queryDbo, updateDbo);
			logger.debug("UpdateResult in catch block: " + updateResult);
			//priceCollection.update(queryDbo, updateDbo, false, false);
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
			MongoCollection priceCollection =  mongoTemplate.getCollection(collectionName);
			priceCollection.updateMany(queryDbo, removeDbo, upsertUpdateOptions);
			//priceCollection.update(queryDbo, removeDbo, true, true);
		} catch (Exception exception) {
			throw new DataAccessException("Exception while removing price", exception);
		}

	}

	public void updateExistingHierarchy(final Price price) {

		final List<PriceHierarchy> priceHierarchyList = price.getPriceHierarchies();
		String nodeId =  priceHierarchyList.get(0).getNodeId();

//		final BasicDBObject updateDbo = new BasicDBObject()
//				 .append("$set", queryDbo)
//				 .append("$set", createdTimestampDbo);
//		updateDbo.append("$addToSet", new BasicDBObject("priceHierarchies", hierarchyDbo));

		Query query = new Query();
		Update update = new Update();

		try {
			query.addCriteria(Criteria.where("_id").is(price.getProductId()));
			//query.addCriteria(Criteria.where("priceHierarchies.$.nodeId").is(nodeId));


//			SamplePrice samplePrice = new SamplePrice();
//			SampleHierarchy sampleHierarchy = new SampleHierarchy();
//			sampleHierarchy.setStatus("Active");
//			sampleHierarchy.setLevel("PriceList");
//			SampleHierarchy sampleHierarchy1 = new SampleHierarchy();
//			sampleHierarchy1.setStatus("Active");
//			sampleHierarchy1.setLevel("Store");
//			List<SampleHierarchy> sampleHierarchies = new ArrayList<>();
//			//sampleHierarchies.add(sampleHierarchy);
//			sampleHierarchies.add(sampleHierarchy1);
//			samplePrice.setPriceHierarchies(priceHierarchyList);
//			samplePrice.setProductId(price.getProductId());
//			samplePrice.setLastUpdatedNodeId(price.getLastUpdatedNodeId());
//			samplePrice.setCreatedTimeStamp(price.getCreatedTimeStamp());
			//
//			update.set("createdTimeStamp", price.getCreatedTimeStamp());
//			update.set("lastUpdatedNodeId", price.getLastUpdatedNodeId());
//			update.set("priceHierarchies.$[myRec]", sampleHierarchies.get(0));
//			update.filterArray("myRec.level", "Store");
			//
			update.set("createdTimeStamp", price.getCreatedTimeStamp());
			update.set("lastUpdatedNodeId", price.getLastUpdatedNodeId());
			priceHierarchyList.get(0).setLastUpdatedEs(Instant.now());
			update.set("assortmentListType", price.getAssortmentListType());
			update.set("priceHierarchies.$[myRec]", priceHierarchyList.get(0));
			update.filterArray("myRec.nodeId", nodeId);



//			update.set("assortmentListType", price.getAssortmentListType());
//       		update.set("priceHierarchies.$[myRec]", priceHierarchyList.get(0));

//			update.set("priceHierarchies.$[myRec].nodeId", price.getPriceHierarchies().get(0).getNodeId() );
//			update.set("priceHierarchies.$[myRec].priceByUnitOfPriceList", price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList());
//			update.set("priceHierarchies.$[myRec].level", price.getPriceHierarchies().get(0).getLevel());
//			update.set("priceHierarchies.$[myRec].lastUpdated", price.getPriceHierarchies().get(0).getLastUpdated());
//			update.set("priceHierarchies.$[myRec].lastUpdatedEs", price.getPriceHierarchies().get(0).getLastUpdatedEs());
//			update.set("priceHierarchies.$[myRec].sapSiteCode", price.getPriceHierarchies().get(0).getSapSiteCode());
//			update.filterArray(Criteria.where("myRec.nodeId"). is(nodeId));
//			update.filterArray("myRec.nodeId", nodeId);


//			update.filterArray("priceHierarchies.$.nodeId", nodeId);
//			update.set("priceHierarchies.$.nodeId", price.getPriceHierarchies().get(0).getNodeId());
//			update.set("priceHierarchies.$.priceByUnitOfPriceList", price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList());
//			update.set("priceHierarchies.$.level", price.getPriceHierarchies().get(0).getLevel());
//			update.set("priceHierarchies.$.lastUpdated", price.getPriceHierarchies().get(0).getLastUpdated());
//			update.set("priceHierarchies.$.lastUpdatedEs", price.getPriceHierarchies().get(0).getLastUpdatedEs());
//			update.set("priceHierarchies.$.sapSiteCode", price.getPriceHierarchies().get(0).getSapSiteCode());


			mongoTemplate.updateFirst(query, update, Price.class);
//			mongoTemplate.updateFirst(new Query(Criteria.where("priceHierarchies.nodeId").is(nodeId)),
//					new Update().set("priceHierarchies.$", hierarchyDbo).set("createdTimeStamp", createdTimestampDbo),collectionName);
			System.out.println("after update");
			//MongoCollection priceCollection =  mongoTemplate.getCollection(collectionName);
			//priceCollection.updateOne(queryDbo, updateDbo, upsertUpdateOptions);
			//	priceCollection.update(queryDbo, updateDbo, true, false);

		} catch (DuplicateKeyException exception) {
			// seems there is an occasional issue when first trying to insert to the collection,
			// so catching and manually inserting just in case.
			mongoTemplate.updateFirst(query, update, Price.class);

			//priceCollection.update(queryDbo, updateDbo, false, false);
		} catch (Exception exception) {
			throw new DataAccessException("Exception while updating price", exception);
		}
	}

	private Date convertLocalDateToMongoDate(final LocalDate localDate) {
		final Instant instant = localDate.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
		return convertInstantToMongoDate(instant);
	}

	private Date convertInstantToMongoDate(final Instant instant) {
		return Date.from(instant);
	}



	private List<PriceInfo> createPriceInfo(List<PriceInfo> priceInfoList) {
		final List<PriceInfo> priceInfoListNew = new ArrayList<>();
		for (final PriceInfo priceInfo : priceInfoList) {
			priceInfoListNew.add(PriceInfoFactory.createPriceInfo(priceInfo, priceInfo.getValidFrom(), priceInfo.getValidTo()));
		}
		return priceInfoListNew;
	}

	private List<PriceInfo> createPriceInfoForDeactivatedTpr(List<PriceInfo> priceInfoList) {
		final List<PriceInfo> priceInfoListNew = new ArrayList<>();
		for (final PriceInfo priceInfo : priceInfoList) {
			priceInfoListNew.add(PriceInfoFactory.createPriceInfoForDeactivatedTprs(priceInfo, priceInfo.getValidFrom(), priceInfo.getValidTo()));
		}
		return priceInfoListNew;
	}


	public Price getBasicPriceQueryPojo(String productId) {
		Price priceQueryPojo = new Price();
		priceQueryPojo.setProductId(productId);
		return priceQueryPojo;

	}

	public Price getCreatedTimeStampPriceQueryPojo(Instant createdTimeStamp, PriceEnums.AssortmentListType assortmentListType, String nodeId) {
		Price createdTimeStampPriceQueryPojo = new Price();
		createdTimeStampPriceQueryPojo.setCreatedTimeStamp(createdTimeStamp);
		createdTimeStampPriceQueryPojo.setAssortmentListType(assortmentListType);
		createdTimeStampPriceQueryPojo.setLastUpdatedNodeId(nodeId);
		logger.info("LastUpdatedNodeId set as:{} at getCreatedTimeStampPriceQueryPojo", createdTimeStampPriceQueryPojo.getLastUpdatedNodeId());
		return createdTimeStampPriceQueryPojo;

	}

	public Price getHierarchyPriceQueryPojo(List<PriceHierarchy> priceHierarchies) {

		Price newPrice = new Price();
		final List<PriceHierarchy> newPriceHierarchyList = new ArrayList<>();
		final List<PriceHierarchy> priceHierarchyList = priceHierarchies;
		final PriceHierarchy newPriceHierarchy = new PriceHierarchy();
		newPriceHierarchy.setNodeId( priceHierarchyList.get(0).getNodeId());
		newPriceHierarchy.setLevel(priceHierarchyList.get(0).getLevel());

		if (priceHierarchyList.get(0).getLevel() == PriceEnums.Level.STORE) {
			newPriceHierarchy.setSapSiteCode(priceHierarchyList.get(0).getSapSiteCode());
		}
		newPriceHierarchy.setLastUpdated(priceHierarchyList.get(0).getLastUpdated());
		newPriceHierarchy.setLastUpdatedEs(Instant.now());

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = priceHierarchyList.get(0).getPriceByUnitOfPriceList();
		final List<PriceByUnitOfPrice> priceByUnitOfPriceListNew = new ArrayList<>();
		for (final PriceByUnitOfPrice priceByUnitOfPrice : priceByUnitOfPriceList) {
			PriceByUnitOfPrice newPriceByUnitOfPrice = new PriceByUnitOfPrice();
			newPriceByUnitOfPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());
			newPriceByUnitOfPrice.setActive(priceByUnitOfPrice.isActive());
			final List<PriceByCurrency> priceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency();
			final List<PriceByCurrency> priceByCurrencyListNew = new ArrayList<>();

			for (final PriceByCurrency priceByCurrency : priceByCurrencyList) {

				final PriceByCurrency priceByCurrencyNew = new PriceByCurrency();
				final List<PriceInfo> vkp0PriceInfoList = createPriceInfo(priceByCurrency.getVkp0PriceInfoList());
				final List<PriceInfo> vka0PriceInfoList = createPriceInfo(priceByCurrency.getVka0PriceInfoList());
				List<PriceInfo> deactivatedTprList = new ArrayList<>();
				if ( null != priceByCurrency.getDeactivatedTprList()) {
					deactivatedTprList = createPriceInfoForDeactivatedTpr(priceByCurrency.getDeactivatedTprList());
				}
				List<PriceInfo> mergedPriceInfoList = createPriceInfo(priceByCurrency.getMergedPriceInfoList());

				priceByCurrencyNew.setCurrency(priceByCurrency.getCurrency());

				priceByCurrencyNew.setVkp0PriceInfoList(vkp0PriceInfoList);

				priceByCurrencyNew.setVka0PriceInfoList(vka0PriceInfoList);

				priceByCurrencyNew.setMergedPriceInfoList(mergedPriceInfoList);

				priceByCurrencyNew.setDeactivatedTprList(deactivatedTprList);

				priceByCurrencyListNew.add(priceByCurrencyNew);

			}
			newPriceByUnitOfPrice.setPriceByCurrency(priceByCurrencyListNew);

			priceByUnitOfPriceListNew.add(newPriceByUnitOfPrice);

		}
		newPriceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceListNew);

		newPriceHierarchyList.add(newPriceHierarchy);
		newPrice.setPriceHierarchies(newPriceHierarchyList);
		return newPrice;

	}

	public BasicDBObject mapPriceToDbobject(Price price)  {
		GsonBuilder builder = new GsonBuilder();
		builder.registerTypeAdapter(Instant.class, new InstantAdapter());
		Gson gson = builder.create();
		String json = gson.toJson(price);
		BasicDBObject basicDbObject = BasicDBObject.parse(json);
		return  basicDbObject ;
	}

	public BasicDBObject mapPriceHierarchyToDbobject( Price priceHierarchy)  {
		GsonBuilder builder = new GsonBuilder();
		builder.registerTypeAdapter(Instant.class, new InstantAdapter());
		builder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
		builder.registerTypeAdapter(BigDecimal.class, new BigDecimalAdapter());
		Gson gson = builder.serializeNulls().create();
		String json = gson.toJson(priceHierarchy);
		BasicDBObject basicDbObject = BasicDBObject.parse(json);
		BasicDBList priceHierarchyList = (BasicDBList) basicDbObject.get("priceHierarchies");
		return (BasicDBObject) priceHierarchyList.get(0);
	}


}
