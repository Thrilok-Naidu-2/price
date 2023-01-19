package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.domain.kafka.ReconciliationData;
import com.marksandspencer.extractor.domain.kafka.PriceInfo;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.PriceByCurrency;
import com.marksandspencer.extractor.domain.kafka.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.kafka.PriceHierarchy;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;

import com.marksandspencer.utils.datetime.InstantUtils;
import org.bson.Document;


import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;


public class PriceFactory {

    private static final String DATA = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private static final String OPERATION_TYPE = "replace";

    private static final String OPERATION_TYPE_UPDATE = "update";

    private static final String DEFAULT_PRODUCT_ID = "000000000060194916";

    public static final String IDOC_NO = "0000001973424154";

    public static final String IDOC_NO1 = "0000001973424155";


    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/prices/v1";

    private static final String SUBJECT = "/api/prices/v1/retailPrice/";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.price.all";

    public static final String CREATED_TIMESTAMP = "2021-04-01T07:01:13Z";

    public static final String CREATED_TIMESTAMP1 = "2021-04-01T07:01:14Z";

    public static final String LAST_UPDATED = "2021-04-01T07:01:10Z";

    public static final PriceEnums.Level ORGANISATION = PriceEnums.Level.ORGANISATION;

    public static final String GBP = "GBP";

    public static final String EUR = "EUR";

    public static final String SINGLE = "Single";

    public static final String MULTI = "MULTI";


    public static RawPriceEvent buildRawPriceEvent(PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr) {
        RawPriceEvent rawPriceEvent = getRawPriceEvent();

        Price fullDocument = buildFullDocument(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, SINGLE, CREATED_TIMESTAMP);
        rawPriceEvent.setFullDocument(fullDocument);


        return rawPriceEvent;
    }

    private static Price buildFullDocument(PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr, String type, String lastUpdated) {
        final Price price = new Price();
        price.setCreatedTimeStamp(InstantUtils.fromIsoDateTime(CREATED_TIMESTAMP));
        price.setId(DEFAULT_PRODUCT_ID);
        price.setLastUpdatedNodeId("1000");
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        PriceHierarchy priceHierarchy = getPriceHierarchy(ORGANISATION, "1000", conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, SINGLE, lastUpdated);
        priceHierarchies.add(priceHierarchy);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RawPriceEvent buildRawPriceEventWithMultipleCurrencies(PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr) {
        RawPriceEvent rawPriceEvent = getRawPriceEvent();

        Price fullDocument = buildFullDocument(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, MULTI, CREATED_TIMESTAMP);
        rawPriceEvent.setFullDocument(fullDocument);


        return rawPriceEvent;
    }

    private static RawPriceEvent getRawPriceEvent() {
        RawPriceEvent rawPriceEvent = new RawPriceEvent();
        RawPriceEvent.ClusterTime clusterTime = new RawPriceEvent.ClusterTime();
        RawPriceEvent.ClusterTimeStamp clusterTimeStamp = new RawPriceEvent.ClusterTimeStamp();
        clusterTimeStamp.setT(1612447509L);
        clusterTime.setClusterTimeStamp(clusterTimeStamp);
        rawPriceEvent.setClusterTime(clusterTime);
        RawPriceEvent.DocumentKey documentKey = new RawPriceEvent.DocumentKey();
        documentKey.setId(DEFAULT_PRODUCT_ID);
        rawPriceEvent.setDocumentKey(documentKey);
        RawPriceEvent.IdData idData = new RawPriceEvent.IdData();
        idData.setData(DATA);
        rawPriceEvent.setId(idData);
        rawPriceEvent.setOperationType(OPERATION_TYPE);
        return rawPriceEvent;
    }

    public static RawPriceEvent buildRawPriceEventWithMultipleCurrenciesWithoutIdoc(PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr) {
        RawPriceEvent rawPriceEvent = getRawPriceEvent();

        Price fullDocument = buildFullDocument(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, MULTI, LAST_UPDATED);
        rawPriceEvent.setFullDocument(fullDocument);


        return rawPriceEvent;
    }

    private static List<PriceByCurrency> getPriceByCurrency(PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr, String type) {
        List<PriceByCurrency> priceByCurrencies = new ArrayList<>();

        if (type.equals(SINGLE)) {
            priceByCurrencies.add(createPriceByCurrency(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, GBP, IDOC_NO, CREATED_TIMESTAMP));
        } else {
            priceByCurrencies.add(createPriceByCurrency(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, GBP, IDOC_NO, CREATED_TIMESTAMP));
            priceByCurrencies.add(createPriceByCurrency(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, EUR, IDOC_NO1, CREATED_TIMESTAMP1));
        }
        return priceByCurrencies;
    }

    private static PriceByCurrency createPriceByCurrency(PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr, String currency, String idocNum, String lastUpdatedTimestamp) {
        PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10.00");
        priceInfo.setConditionType(conditionType);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2020-04-01"));
        priceInfo.setValidTo(LocalDate.parse("9999-12-31"));
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setLastUpdated(InstantUtils.fromIsoDateTime(lastUpdatedTimestamp));
        reconciliationData.setIdocNumber(idocNum);
        priceInfo.setReconciliationData(reconciliationData);
        List<PriceInfo> priceInfos = new ArrayList<>();
        priceInfos.add(priceInfo);
        if (isPriceInfo) {
            priceByCurrency.setVkp0PriceInfoList(priceInfos);
            priceByCurrency.setPriceInfoList(priceInfos);
        } else {
            priceByCurrency.setPriceInfoList(new ArrayList<>());
        }

        if (isDeactivatedTpr) {
            priceByCurrency.setDeactivatedTprList(priceInfos);

        } else {
            priceByCurrency.setDeactivatedTprList(new ArrayList<>());

        }
        return priceByCurrency;
    }

    public static PriceHierarchy getPriceHierarchy(PriceEnums.Level level, String nodeId, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr, String type, String lastUpdated) {
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setLastUpdated(InstantUtils.fromIsoDateTime(lastUpdated));
        priceHierarchy.setLevel(level);
        priceHierarchy.setNodeId(nodeId);
        List<PriceByUnitOfPrice> priceByUnitOfPrices = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
        List<PriceByCurrency> priceByCurrencies = getPriceByCurrency(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, type);


        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencies);
        priceByUnitOfPrices.add(priceByUnitOfPrice);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPrices);
        return priceHierarchy;
    }


    public static PriceEvent buildPriceEvent() {
        PriceEvent priceEvent = new PriceEvent();
        priceEvent.setDatacontenttype(CONTENT_TYPE);
        priceEvent.setId(DATA);
        priceEvent.setIdoc(IDOC_NO);
        priceEvent.setSource(SOURCE);
        priceEvent.setSpecversion(SPEC_VERSION);
        final Instant instant = Instant.parse("2021-02-05T17:40:36Z");
        priceEvent.setTime(instant);
        priceEvent.setType(TYPE);
        priceEvent.setSubject(SUBJECT);
        com.marksandspencer.extractor.domain.event.Price price = new com.marksandspencer.extractor.domain.event.Price();
        priceEvent.setData(price);
        return priceEvent;
    }

    public static RawPriceEvent buildRawPriceEventForUpdate(PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean isPriceInfo, boolean isDeactivatedTpr) {
        RawPriceEvent rawPriceEvent = getRawPriceEvent();
        rawPriceEvent.setOperationType(OPERATION_TYPE_UPDATE);
        Price fullDoc = buildFullDocument(conditionType, conditionTypeSap, isPriceInfo, isDeactivatedTpr, SINGLE, CREATED_TIMESTAMP);
        rawPriceEvent.setFullDocument(fullDoc);
        RawPriceEvent.UpdateDescription updateDescription = new RawPriceEvent.UpdateDescription();
        updateDescription.setUpdatedFields(getDocument());
        rawPriceEvent.setUpdateDescription(updateDescription);
        return rawPriceEvent;
    }

    public static Document getDocument() {
        LinkedHashMap hierarchy =  new LinkedHashMap();
        hierarchy.put("nodeId", "1000");
        Document doc = new Document().append("priceHierarchies.6", hierarchy);
        return doc;
    }

    public static Document getDocumentForNewNodeId() {
        LinkedHashMap hierarchy1 =  new LinkedHashMap();
        hierarchy1.put("nodeId", "1000");
        LinkedHashMap hierarchy2 =  new LinkedHashMap();
        hierarchy2.put("nodeId", "11");
        ArrayList<LinkedHashMap> hierarchies = new ArrayList<>();
        hierarchies.add(hierarchy1);
        hierarchies.add(hierarchy2);
        Document doc = new Document().append("lastUpdatedNodeId", "11").append("priceHierarchies", hierarchies);
        return doc;
    }
}

