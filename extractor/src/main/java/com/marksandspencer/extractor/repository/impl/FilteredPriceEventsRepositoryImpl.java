package com.marksandspencer.extractor.repository.impl;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.marksandspencer.extractor.adapter.BigDecimalAdapter;
import com.marksandspencer.extractor.adapter.InstantAdapter;
import com.marksandspencer.extractor.adapter.LocalDateAdapter;
import com.marksandspencer.extractor.domain.persistence.Assortment;
import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.exception.DataAccessException;
import com.marksandspencer.extractor.factory.PriceInfoFactory;
import com.marksandspencer.extractor.repository.FilteredPriceEventRepositoryCustom;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import com.mongodb.DuplicateKeyException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Component
public class FilteredPriceEventsRepositoryImpl implements FilteredPriceEventRepositoryCustom {


    @Value("${spring.data.mongodb.filteredPriceEventsCollectionName}")
    private String collectionName;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private FilteredPriceEventsRepository filteredPriceEventsRepository;

    final UpdateOptions upsertUpdateOptions = new UpdateOptions().upsert(true);

    public void updateAssortmentList(final FilteredPriceEvents filteredPriceEvent) {

        final BasicDBObject queryDbo = mapFilteredPriceToDbobject(getBasicFilteredPriceQueryPojo(filteredPriceEvent.getIdocNumber()));
        final List<Assortment> assortmentList = filteredPriceEvent.getAssortmentList();
        final BasicDBObject assortmentDbo = mapAssortmentToDbobject(getAssortmentQueryPojo(assortmentList));
        final BasicDBObject rootElementsDbo = mapFilteredPriceToDbobject(getRootElementsPriceQueryPojo(filteredPriceEvent));

        final BasicDBObject updateDbo = new BasicDBObject()
                .append("$set", rootElementsDbo);

        updateDbo.append("$addToSet", new BasicDBObject("assortmentList", assortmentDbo));
        System.out.println("before update " + queryDbo.toJson());


        try {
            MongoCollection priceCollection = mongoTemplate.getCollection(collectionName);
            priceCollection.updateOne(queryDbo, updateDbo, upsertUpdateOptions);

        } catch (DuplicateKeyException exception) {
            MongoCollection priceCollection = mongoTemplate.getCollection(collectionName);
            priceCollection.updateOne(queryDbo, updateDbo);
        } catch (Exception exception) {
            throw new DataAccessException("Exception while updating filtered price events", exception);
        }
    }


    public FilteredPriceEvents getBasicFilteredPriceQueryPojo(String idocNumber) {
        FilteredPriceEvents priceQueryPojo = new FilteredPriceEvents();
        priceQueryPojo.setIdocNumber(idocNumber);
        return priceQueryPojo;

    }


    public FilteredPriceEvents getRootElementsPriceQueryPojo(FilteredPriceEvents filteredPriceEvents) {
        FilteredPriceEvents rootElementsPriceQueryPojo = new FilteredPriceEvents();
        rootElementsPriceQueryPojo.setTopic(filteredPriceEvents.getTopic());
        rootElementsPriceQueryPojo.setOffset(filteredPriceEvents.getOffset());
        rootElementsPriceQueryPojo.setMessageId(filteredPriceEvents.getMessageId());
        rootElementsPriceQueryPojo.setLastUpdatedSource(filteredPriceEvents.getLastUpdatedSource());
        rootElementsPriceQueryPojo.setLastUpdatedEs(filteredPriceEvents.getLastUpdatedEs());
        return rootElementsPriceQueryPojo;

    }

    public FilteredPriceEvents getAssortmentQueryPojo(List<Assortment> assortmentList) {

        FilteredPriceEvents newFilteredPriceEvent = new FilteredPriceEvents();
        newFilteredPriceEvent.setAssortmentList(assortmentList);
        return newFilteredPriceEvent;

    }

    public BasicDBObject mapFilteredPriceToDbobject(FilteredPriceEvents filteredPriceEvents) {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Instant.class, new InstantAdapter());
        Gson gson = builder.create();
        String json = gson.toJson(filteredPriceEvents);
        BasicDBObject basicDbObject = BasicDBObject.parse(json);
        return basicDbObject;
    }

    public BasicDBObject mapAssortmentToDbobject(FilteredPriceEvents assortment) {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Instant.class, new InstantAdapter());
        builder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
        builder.registerTypeAdapter(BigDecimal.class, new BigDecimalAdapter());
        Gson gson = builder.serializeNulls().create();
        String json = gson.toJson(assortment);
        BasicDBObject basicDbObject = BasicDBObject.parse(json);
        BasicDBList assortmentList = (BasicDBList) basicDbObject.get("assortmentList");
        return (BasicDBObject) assortmentList.get(0);
    }


}
