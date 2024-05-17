package com.marksandspencer.extractor.utils;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PriceMessageCreator {

    private static final String PRODUCT_ID_1 = "000000000060109377";

    private static final String PRODUCT_ID_2 = "000000000060109378";

    public static Price createBareMinimumPriceMsg( boolean hierarchyWithoutExpectedGln) {
        Price priceMsg = new Price();
        priceMsg.setProductId(PRODUCT_ID_1);
        priceMsg.setLastUpdatedNodeId("22");
        priceMsg.setAssortmentListType(PriceEnums.AssortmentListType.Foods);
        priceMsg.setCreatedTimeStamp(Instant.now());
        if (hierarchyWithoutExpectedGln) {
            priceMsg.setPriceHierarchies(createPriceHierarchyWithoutExpectedGln());
        } else {
            priceMsg.setPriceHierarchies(createPriceHierarchy());
        }
        return priceMsg;
    }

    private static List<PriceHierarchy> createPriceHierarchyWithoutExpectedGln() {
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(createHierarchyForPriceList("22"));
        priceHierarchies.add(createHierarchyForStore("5012068011849", "1185",  "0500039906"));
        priceHierarchies.add(createHierarchyForStore("5012068014536", "1454",  "0500032994"));
        priceHierarchies.add(createHierarchyForPriceList("C7"));
        return priceHierarchies;
    }

    private static List<PriceHierarchy> createPriceHierarchy() {
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(createHierarchyForPriceList("22"));
        priceHierarchies.add(createHierarchyForStore("5012068011848", "1184",  "0500039905"));
        priceHierarchies.add(createHierarchyForStore("5012068014535", "1453",  "0500032993"));
        priceHierarchies.add(createHierarchyForPriceList("C6"));
        return priceHierarchies;

    }

    private static PriceHierarchy createHierarchyForPriceList(String nodeId) {
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(nodeId);
        priceHierarchy.setLastUpdated(Instant.now());
        priceHierarchy.setLevel(PriceEnums.Level.PRICELIST);
        priceHierarchy.setLastUpdatedEs(Instant.now());
        priceHierarchy.setSapSiteCode(null);
        priceHierarchy.setPriceByUnitOfPriceList(createPriceByUnitOfPriceList(PriceEnums.Level.PRICELIST, null));
        return priceHierarchy;

    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPriceList(PriceEnums.Level level, String promotionId) {
        List<PriceByUnitOfPrice> priceByUnitOfPrices = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
        priceByUnitOfPrice.setActive(true);
        if (level.equals(PriceEnums.Level.PRICELIST)) {
            priceByUnitOfPrice.setPriceByCurrency(createPriceByCurrencyForRetail());
        } else if (level.equals(PriceEnums.Level.STORE)) {
            priceByUnitOfPrice.setPriceByCurrency(createPriceByCurrencyForStore(promotionId));
        }
        priceByUnitOfPrices.add(priceByUnitOfPrice);
        return priceByUnitOfPrices;

    }

    private static List<PriceByCurrency> createPriceByCurrencyForStore(String promotionId) {
        List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
        PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency("EUR");
        priceByCurrency.setVkp0PriceInfoList(new ArrayList<PriceInfo>());
        priceByCurrency.setVka0PriceInfoList(createVka0PriceInfoList(promotionId));
        priceByCurrency.setMergedPriceInfoList(createVka0PriceInfoList(promotionId));
        priceByCurrencies.add(priceByCurrency);
        return priceByCurrencies;
    }

    private static List<PriceInfo> createVka0PriceInfoList(String promotionId) {
        List<PriceInfo> vka0PriceInfo = new ArrayList<>();
        PriceInfo priceInfo1 = new PriceInfo();
        priceInfo1.setValidFrom(LocalDate.parse("2017-08-30"));
        priceInfo1.setValidTo(LocalDate.parse("2021-09-24"));
        priceInfo1.setConditionType(PriceEnums.ConditionType.TPR);
        priceInfo1.setAmount(BigDecimal.valueOf(2.10));
        priceInfo1.setReconciliationData(createReconciliationData());
        priceInfo1.setPromotion(promotionId);
        priceInfo1.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo1.setMarkdownIndicator(false);
        priceInfo1.setUnitQty(1);

        vka0PriceInfo.add(priceInfo1);
        PriceInfo priceInfo2 = new PriceInfo();
        priceInfo2.setValidFrom(LocalDate.parse("2021-09-25"));
        priceInfo2.setValidTo(LocalDate.parse("2022-10-31"));
        priceInfo2.setConditionType(PriceEnums.ConditionType.TPR);
        priceInfo2.setAmount(BigDecimal.valueOf(2.10));
        priceInfo2.setReconciliationData(createReconciliationData());
        priceInfo2.setPromotion("0500032992");
        priceInfo2.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo2.setMarkdownIndicator(false);
        priceInfo2.setUnitQty(1);
        vka0PriceInfo.add(priceInfo2);
        return vka0PriceInfo;
    }

    private static List<PriceByCurrency> createPriceByCurrencyForRetail() {
        List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
        PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency("EUR");
        priceByCurrency.setVkp0PriceInfoList(createVkp0PriceInfoList());
        priceByCurrency.setVka0PriceInfoList(new ArrayList<PriceInfo>());
        priceByCurrency.setMergedPriceInfoList(createVkp0PriceInfoList());
        priceByCurrencies.add(priceByCurrency);
        return priceByCurrencies;

    }

    private static List<PriceInfo> createVkp0PriceInfoList() {
        List<PriceInfo> vkp0PriceInfo = new ArrayList<>();
        PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(LocalDate.parse("2016-12-30"));
        priceInfo.setValidTo(LocalDate.parse("9999-12-31"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setAmount(BigDecimal.valueOf(3.49));
        priceInfo.setReconciliationData(createReconciliationData());
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setUnitQty(1);
        vkp0PriceInfo.add(priceInfo);
        return vkp0PriceInfo;

    }

    private static PriceHierarchy createHierarchyForStore(String gln, String sapSiteCode, String promotionId) {
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(gln);
        priceHierarchy.setLastUpdated(Instant.now());
        priceHierarchy.setLevel(PriceEnums.Level.STORE);
        priceHierarchy.setLastUpdatedEs(Instant.now());
        priceHierarchy.setSapSiteCode(sapSiteCode);
        priceHierarchy.setPriceByUnitOfPriceList(createPriceByUnitOfPriceList(PriceEnums.Level.STORE, promotionId));
        return priceHierarchy;
    }

    private static ReconciliationData createReconciliationData() {
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setLastUpdated(Instant.now());
        reconciliationData.setMessageId("166f2b7f0e6211e9887300001a80b5be");
        reconciliationData.setIdocNumber("0000001971801059");
        return reconciliationData;

    }


    public static List<GlnToSapSiteCodeCache> createBareMinimumGlnToSapSiteCodeData() {
        List<GlnToSapSiteCodeCache> glnToSapSiteCodeCaches = new ArrayList<>();
        GlnToSapSiteCodeCache glnToSapSiteCodeCache1 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache1.setId("5012068011848");
        glnToSapSiteCodeCache1.setValue("1184");
        GlnToSapSiteCodeCache glnToSapSiteCodeCache2 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache2.setId("5012068014535");
        glnToSapSiteCodeCache2.setValue("1453");
        glnToSapSiteCodeCaches.add(glnToSapSiteCodeCache1);
        glnToSapSiteCodeCaches.add(glnToSapSiteCodeCache2);
        return glnToSapSiteCodeCaches;

    }

    public static List<GlnToSapSiteCodeCache> createBareMinimumInValidGlnToSapSiteCodeData() {
        List<GlnToSapSiteCodeCache> glnToSapSiteCodeCaches = new ArrayList<>();
        GlnToSapSiteCodeCache glnToSapSiteCodeCache1 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache1.setId("5012068011855");
        glnToSapSiteCodeCache1.setValue("1186");
        GlnToSapSiteCodeCache glnToSapSiteCodeCache2 = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache2.setId("5012068014539");
        glnToSapSiteCodeCache2.setValue("1457");
        glnToSapSiteCodeCaches.add(glnToSapSiteCodeCache1);
        glnToSapSiteCodeCaches.add(glnToSapSiteCodeCache2);
        return glnToSapSiteCodeCaches;
    }

    public static Price createBareMinimumPriceMsgWithTwoPriceByCurrency( boolean hierarchyWithoutExpectedGln) {
        Price priceMsg = new Price();
        priceMsg.setProductId(PRODUCT_ID_2);
        priceMsg.setLastUpdatedNodeId("23");
        priceMsg.setAssortmentListType(PriceEnums.AssortmentListType.Foods);
        priceMsg.setCreatedTimeStamp(Instant.now());
        if (hierarchyWithoutExpectedGln) {
            priceMsg.setPriceHierarchies(createPriceHierarchyWithoutExpectedGln());
        } else {
            priceMsg.setPriceHierarchies(createPriceHierarchyWithTwoPriceByCurrency());
        }
        return priceMsg;
    }

    private static List<PriceHierarchy> createPriceHierarchyWithTwoPriceByCurrency() {
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(createHierarchyForPriceList("23"));
        priceHierarchies.add(createHierarchyForStoreWithTwoPriceByCurrency("5012068011848", "1184",  "0500039000"));
        priceHierarchies.add(createHierarchyForStoreWithTwoPriceByCurrency("5012068014535", "1453",  "0500032111"));
        priceHierarchies.add(createHierarchyForPriceList("C6"));
        return priceHierarchies;

    }

    private static PriceHierarchy createHierarchyForStoreWithTwoPriceByCurrency(String gln, String sapSiteCode, String promotionId) {
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(gln);
        priceHierarchy.setLastUpdated(Instant.now());
        priceHierarchy.setLevel(PriceEnums.Level.STORE);
        priceHierarchy.setLastUpdatedEs(Instant.now());
        priceHierarchy.setSapSiteCode(sapSiteCode);
        priceHierarchy.setPriceByUnitOfPriceList(createPriceByUnitOfPriceListWithTwoPriceByCurrency(PriceEnums.Level.STORE, promotionId));
        return priceHierarchy;
    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPriceListWithTwoPriceByCurrency(PriceEnums.Level level, String promotionId) {
        List<PriceByUnitOfPrice> priceByUnitOfPrices = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
        priceByUnitOfPrice.setActive(true);
        if (level.equals(PriceEnums.Level.PRICELIST)) {
            priceByUnitOfPrice.setPriceByCurrency(createPriceByCurrencyForRetail());
        } else if (level.equals(PriceEnums.Level.STORE)) {
            priceByUnitOfPrice.setPriceByCurrency(createPriceByCurrencyForStoreTwoPriceByCurrency(promotionId));
        }
        priceByUnitOfPrices.add(priceByUnitOfPrice);
        return priceByUnitOfPrices;

    }

    private static List<PriceByCurrency> createPriceByCurrencyForStoreTwoPriceByCurrency(String promotionId) {
        List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
        PriceByCurrency priceByCurrency1 = new PriceByCurrency();
        priceByCurrency1.setCurrency("EUR");
        priceByCurrency1.setVkp0PriceInfoList(new ArrayList<PriceInfo>());
        priceByCurrency1.setVka0PriceInfoList(createVka0PriceInfoListTwoPriceByCurrency(promotionId));
        priceByCurrency1.setMergedPriceInfoList(createVka0PriceInfoListTwoPriceByCurrency(promotionId));
        priceByCurrencies.add(priceByCurrency1);

        PriceByCurrency priceByCurrency2 = new PriceByCurrency();
        priceByCurrency2.setCurrency("INR");
        priceByCurrency2.setVkp0PriceInfoList(new ArrayList<PriceInfo>());
        priceByCurrency2.setVka0PriceInfoList(createVka0PriceInfoListTwoPriceByCurrency("0500039905"));
        priceByCurrency2.setMergedPriceInfoList(createVka0PriceInfoListTwoPriceByCurrency("0500039905"));
        priceByCurrencies.add(priceByCurrency2);
        return priceByCurrencies;
    }

    private static List<PriceInfo> createVka0PriceInfoListTwoPriceByCurrency(String promotionId) {
        List<PriceInfo> vka0PriceInfo = new ArrayList<>();
        PriceInfo priceInfo1 = new PriceInfo();
        priceInfo1.setValidFrom(LocalDate.parse("2017-08-30"));
        priceInfo1.setValidTo(LocalDate.parse("2021-09-24"));
        priceInfo1.setConditionType(PriceEnums.ConditionType.TPR);
        priceInfo1.setAmount(BigDecimal.valueOf(2.10));
        priceInfo1.setReconciliationData(createReconciliationData());
        priceInfo1.setPromotion(promotionId);
        priceInfo1.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo1.setMarkdownIndicator(false);
        priceInfo1.setUnitQty(1);

        vka0PriceInfo.add(priceInfo1);
        PriceInfo priceInfo2 = new PriceInfo();
        priceInfo2.setValidFrom(LocalDate.parse("2021-09-25"));
        priceInfo2.setValidTo(LocalDate.parse("2022-10-31"));
        priceInfo2.setConditionType(PriceEnums.ConditionType.TPR);
        priceInfo2.setAmount(BigDecimal.valueOf(2.10));
        priceInfo2.setReconciliationData(createReconciliationData());
        priceInfo2.setPromotion("0500032992");
        priceInfo2.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo2.setMarkdownIndicator(false);
        priceInfo2.setUnitQty(1);
        vka0PriceInfo.add(priceInfo2);
        return vka0PriceInfo;
    }
}
