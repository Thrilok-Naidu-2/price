package com.marksandspencer.extractor.repository.impl;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.marksandspencer.extractor.adapter.BigDecimalAdapter;
import com.marksandspencer.extractor.adapter.InstantAdapter;
import com.marksandspencer.extractor.adapter.LocalDateAdapter;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.exception.DataAccessException;
import com.marksandspencer.extractor.factory.PriceInfoFactory;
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
import java.util.ArrayList;
import java.util.List;


@Component
public class PriceRepositoryImpl implements PriceRepositoryCustom {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Autowired
    private MongoTemplate mongoTemplate;

    private String priceHierarchies = "priceHierarchies";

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
        updateDbo.append("$addToSet", new BasicDBObject(priceHierarchies, hierarchyDbo));



        try {
            MongoCollection<?> priceCollection =  mongoTemplate.getCollection(collectionName);
            UpdateResult updateResult = priceCollection.updateOne(queryDbo, updateDbo, upsertUpdateOptions);
            logger.debug("UpdateResult : {} ", updateResult);

        } catch (DuplicateKeyException exception) {
            // seems there is an occasional issue when first trying to insert to the collection,
            // so catching and manually inserting just in case.
            MongoCollection<?> priceCollection =  mongoTemplate.getCollection(collectionName);
            UpdateResult updateResult = priceCollection.updateOne(queryDbo, updateDbo);
            logger.debug("UpdateResult in catch block: {}", updateResult);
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
        removeDbo.put("$pull", new BasicDBObject(priceHierarchies, hierarchyDbo));
        try {
            MongoCollection priceCollection =  mongoTemplate.getCollection(collectionName);
            priceCollection.updateMany(queryDbo, removeDbo, upsertUpdateOptions);
        } catch (Exception exception) {
            throw new DataAccessException("Exception while removing price", exception);
        }

    }

    public void updateExistingHierarchy(final Price price) {

        final List<PriceHierarchy> priceHierarchyList = price.getPriceHierarchies();
        String nodeId =  priceHierarchyList.get(0).getNodeId();

        Query query = new Query();
        Update update = new Update();

        try {
            query.addCriteria(Criteria.where("_id").is(price.getProductId()));
            update.set("createdTimeStamp", price.getCreatedTimeStamp());
            update.set("lastUpdatedNodeId", price.getLastUpdatedNodeId());
            priceHierarchyList.get(0).setLastUpdatedEs(Instant.now());
            update.set("assortmentListType", price.getAssortmentListType());
            update.set("priceHierarchies.$[myRec]", priceHierarchyList.get(0));
            update.filterArray("myRec.nodeId", nodeId);

            mongoTemplate.updateFirst(query, update, Price.class);
            logger.info("After update");
        } catch (DuplicateKeyException exception) {

            mongoTemplate.updateFirst(query, update, Price.class);

            /*
            seems there is an occasional issue when first trying to insert to the collection,
            so catching and manually inserting just in case */
        } catch (Exception exception) {
            throw new DataAccessException("Exception while updating price", exception);
        }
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

        final List<PriceHierarchy> newPriceHierarchyList = new ArrayList<>();
        final List<PriceHierarchy> priceHierarchyList = priceHierarchies;
        final PriceHierarchy newPriceHierarchy = new PriceHierarchy();
        newPriceHierarchy.setNodeId(priceHierarchyList.get(0).getNodeId());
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
                if (null != priceByCurrency.getDeactivatedTprList()) {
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
        Price newPrice = new Price();
        newPrice.setPriceHierarchies(newPriceHierarchyList);
        return newPrice;

    }

    public BasicDBObject mapPriceToDbobject(Price price)  {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Instant.class, new InstantAdapter());
        Gson gson = builder.create();
        String json = gson.toJson(price);
        BasicDBObject basicDbObject = BasicDBObject.parse(json);
        return  basicDbObject;
    }

    public BasicDBObject mapPriceHierarchyToDbobject(Price priceHierarchy)  {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Instant.class, new InstantAdapter());
        builder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
        builder.registerTypeAdapter(BigDecimal.class, new BigDecimalAdapter());
        Gson gson = builder.serializeNulls().create();
        String json = gson.toJson(priceHierarchy);
        BasicDBObject basicDbObject = BasicDBObject.parse(json);
        BasicDBList priceHierarchyList = (BasicDBList) basicDbObject.get(priceHierarchies);
        return (BasicDBObject) priceHierarchyList.get(0);
    }


}
