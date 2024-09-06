package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceByCurrency;
import com.marksandspencer.dataextract.domain.PriceByUnitOfPrice;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.WholesalePrice;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

public class PriceFactory {

    private static final String BP_SALESORG = "6000";

    private static final String MAINCHAIN_SALESORG = "1000";

    private static final String MIN_SELLPRICE = "A9";

    private static final String WHOLESALE_NODEID = "88";

    private static final String PRICELIST_NODEID = "21";

    private static final String STORE_NODE_ID = "1001";

    private static final String STORE_NODE_ID_TPR = "1003";

    private static final String STORE_NODE_ID1 = "1002";

    private static final String CURRENCY_GBP = "GBP";

    private static final String BP_PRICELIST = "21";

    public static List<RetailPrice> buildRetailPriceDataAsList() {

        LocalDate today = LocalDate.of(2019, 03, 8);

        LocalDate historicEndDate = today.minusDays(2);

        LocalDate futureEndDate = today.plusDays(2);
        RetailPrice price1 = createRetailTprPrice("10001", futureEndDate);
        RetailPrice price2 = createRetailTprPrice("10002", futureEndDate);
        RetailPrice price3 = createRetailTprPrice("10003", historicEndDate);

        return asList(price1, price2, price3);

    }

    public static List<Price> buildWholesalePriceDataAsList() {

        LocalDate today = LocalDate.of(2019, 03, 8);

        LocalDate historicEndDate = today.minusDays(2);

        LocalDate futureEndDate = today.plusDays(2);
        Price price1 = createDefaultWholesalePrice("10001", futureEndDate, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
        Price price2 = createDefaultWholesalePrice("10002", futureEndDate, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
        Price price3 = createDefaultWholesalePrice("10003", historicEndDate, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);

        return asList(price1, price2, price3);

    }

    public static RetailPrice createRetailTprPrice(final String productId, LocalDate validToDate) {
        return createDefaultRetailPrice(productId, validToDate, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
    }

    public static RetailPrice createMinPrice(final String productId, LocalDate validToDate) {
        return createDefaultRetailPrice(productId, validToDate, PriceEnums.ConditionType.MinPrice, PriceEnums.ConditionTypeSap.ZMSP);
    }

    public static RetailPrice createDefaultRetailPrice(final String productId, LocalDate validToDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {

        LocalDate startDate = LocalDate.of(2019, 03, 8);
        startDate = startDate.minusDays(99);

        LocalDate lastUpdated = LocalDate.of(2019, 03, 8);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate, conditionType, conditionTypeSap);
        final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, "5000", lastUpdated);
        final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  "20", lastUpdated);
        final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  STORE_NODE_ID, lastUpdated);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(salesOrgPriceHierarchy);
        priceHierarchies.add(priceListPriceHierarchy);
        priceHierarchies.add(storePriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }

    public static WholesalePrice createDefaultWholesalePrice(final String productId, LocalDate validToDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {

        LocalDate startDate = LocalDate.of(2019, 03, 8);

        startDate = startDate.minusDays(99);

        LocalDate lastUpdated = LocalDate.of(2019, 03, 8);


        final WholesalePrice price = new WholesalePrice();
        price.setProductId(productId);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate, conditionType, conditionTypeSap);
        final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, WHOLESALE_NODEID, lastUpdated);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceListPriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPriceList(final LocalDate validToDate, final LocalDate startDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {
        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();

        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);

        final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList(validToDate, startDate, conditionType, conditionTypeSap);

        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPriceListWithMergedTprPrice(final LocalDate validFromDate, final LocalDate validToDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, LocalDate tprStarDate, LocalDate tprEndDate) {
        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();

        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);

        final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyListWithTprMergedPrice(validFromDate, validToDate, conditionType, conditionTypeSap, tprStarDate, tprEndDate);

        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPriceListWithTprDetails(final LocalDate validToDate, final LocalDate startDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {
        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();

        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);

        final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyListWithTprDetails(validToDate, startDate, conditionType, conditionTypeSap);

        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    private static List<PriceByUnitOfPrice> createMultiPriceByUnitOfPriceList(final LocalDate validToDate, final LocalDate startDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {
        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();

        final PriceByUnitOfPrice priceByUnitOfPriceKgm = new PriceByUnitOfPrice();
        priceByUnitOfPriceKgm.setActive(false);
        priceByUnitOfPriceKgm.setUnitOfPrice(PriceEnums.UnitOfPrice.KGM);

        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);

        final PriceByUnitOfPrice priceByUnitOfPriceLtr = new PriceByUnitOfPrice();
        priceByUnitOfPriceLtr.setActive(false);
        priceByUnitOfPriceLtr.setUnitOfPrice(PriceEnums.UnitOfPrice.LTR);

        final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList(validToDate, startDate, conditionType, conditionTypeSap);

        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceKgm.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        priceByUnitOfPriceList.add(priceByUnitOfPriceKgm);
        priceByUnitOfPriceList.add(priceByUnitOfPriceLtr);
        return priceByUnitOfPriceList;
    }

    private static List<PriceByCurrency> createPriceByCurrencyList(final LocalDate validToDate, final LocalDate startDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {
        final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();

        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(CURRENCY_GBP);
        priceByCurrency.setVka0PriceInfoList(getPriceInfos(validToDate, startDate, conditionType, conditionTypeSap));
        priceByCurrency.setVkp0PriceInfoList(getPriceInfos(validToDate, startDate, conditionType, conditionTypeSap));
        priceByCurrency.setPriceInfoList(getPriceInfos(validToDate, startDate, conditionType, conditionTypeSap));

        priceByCurrencyList.add(priceByCurrency);
        return priceByCurrencyList;
    }

    private static List<PriceByCurrency> createPriceByCurrencyListWithTprMergedPrice(final LocalDate salePriceStartDate, final LocalDate salePriceEndDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, final LocalDate tprStartDate, final LocalDate tprEndDate) {
        boolean isTprRequired;
        if (tprStartDate != null && tprEndDate != null) {
            isTprRequired = true;
        } else {
            isTprRequired = false;
        }
        if (isTprRequired && (salePriceStartDate.equals(tprStartDate) || salePriceStartDate.isAfter(tprStartDate) || salePriceEndDate.equals(tprEndDate) || salePriceEndDate.isBefore(tprEndDate))) {
            throw new IllegalArgumentException("TPR start and end dates should be within sale start and end date");
        }
        final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>(1);

        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(CURRENCY_GBP);
        List<PriceInfo> vkpoPriceInfoList = new ArrayList(1);
        vkpoPriceInfoList.add(getPriceInfo(salePriceStartDate, salePriceEndDate, conditionType, conditionTypeSap, "70"));
        priceByCurrency.setVkp0PriceInfoList(vkpoPriceInfoList);
        if (isTprRequired) {
            List<PriceInfo> vka0PriceInfoList = new ArrayList<>(1);
            PriceInfo vka0PriceInfo = getPriceInfo(tprStartDate, tprEndDate, conditionType, conditionTypeSap, "65");
            vka0PriceInfoList.add(vka0PriceInfo);
            priceByCurrency.setVka0PriceInfoList(vka0PriceInfoList);

            LocalDate adjustedFirstSalePriceEndDate = tprStartDate.minusDays(1);
            LocalDate adjustedSecondSalePriceStartDate = tprEndDate.plusDays(1);

            List<PriceInfo> mergedPriceInfoList = new ArrayList<>(3);
            mergedPriceInfoList.add(getPriceInfo(salePriceStartDate, adjustedFirstSalePriceEndDate, conditionType, conditionTypeSap, "70"));
            mergedPriceInfoList.add(vka0PriceInfo);
            mergedPriceInfoList.add(getPriceInfo(adjustedSecondSalePriceStartDate, salePriceEndDate, conditionType, conditionTypeSap, "70"));
            priceByCurrency.setPriceInfoList(mergedPriceInfoList);
        } else {
            priceByCurrency.setPriceInfoList(vkpoPriceInfoList);
        }


        priceByCurrencyList.add(priceByCurrency);
        return priceByCurrencyList;
    }

    private static List<PriceByCurrency> createPriceByCurrencyListWithTprDetails(final LocalDate validToDate, final LocalDate startDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {
        final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();

        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(CURRENCY_GBP);
        priceByCurrency.setVka0PriceInfoList(getPriceInfosWithTprDetails(validToDate, startDate, conditionType, conditionTypeSap));
        priceByCurrency.setVkp0PriceInfoList(getPriceInfos(validToDate, startDate, conditionType, conditionTypeSap));
        priceByCurrency.setPriceInfoList(getPriceInfosWithTprDetails(validToDate, startDate, conditionType, conditionTypeSap));

        priceByCurrencyList.add(priceByCurrency);
        return priceByCurrencyList;
    }

    private static ArrayList<PriceInfo> getPriceInfos(final LocalDate validToDate, final LocalDate startDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(startDate);
        priceInfo.setValidTo(validToDate);
        priceInfo.setAmount("10090");
        priceInfo.setConditionType(conditionType);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setUnitQty(0);
        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
        return priceInfoList;
    }

    private static PriceInfo getPriceInfo(final LocalDate validFromDate, final LocalDate validToDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, String amount) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFromDate);
        priceInfo.setValidTo(validToDate);
        priceInfo.setAmount(amount);
        priceInfo.setConditionType(conditionType);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setUnitQty(0);
        return priceInfo;
    }

    private static ArrayList<PriceInfo> getPriceInfosWithTprDetails(final LocalDate validToDate, final LocalDate startDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(startDate);
        priceInfo.setValidTo(validToDate);
        priceInfo.setAmount("10090");
        priceInfo.setConditionType(conditionType);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setUnitQty(0);
        priceInfo.setTprDescription("GenuineTPR");
        priceInfo.setTprType("0001");
        priceInfo.setFoodsLastRetailPrice("20");

        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
        return priceInfoList;
    }

    public static RetailPrice createPriceListPriceAndStorePrice(final String productId, final String priceListId, final String storeNodeId, final LocalDate lastUpdated, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {

        LocalDate startDate = LocalDate.of(2019, 03, 8);

        startDate = startDate.minusDays(99);

        LocalDate validToDate = LocalDate.of(2019, 03, 8).plusDays(2);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate, conditionType, conditionTypeSap);

        final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, priceListId, lastUpdated);
        final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, storeNodeId, lastUpdated);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceListPriceHierarchy);
        priceHierarchies.add(storePriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }


    public static RetailPrice createSinglePriceListPrice(final String productId, String nodeId, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {

        LocalDate startDate = LocalDate.of(2019, 03, 8);
        startDate = startDate.minusDays(99);

        LocalDate validToDate = LocalDate.of(2019, 03, 8).plusDays(2);

        LocalDate lastUpdated = LocalDate.of(2019, 03, 8);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate, conditionType, conditionTypeSap);

        final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  nodeId, lastUpdated);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(salesOrgPriceHierarchy);
        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }

    public static RetailPrice createSinglePriceListPriceWithTprMergedPrice(final String productId, String nodeId, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap, boolean shouldIncludeTpr) {

        LocalDate validFromDate = LocalDate.of(2019, 03, 15);
        LocalDate validToDate = LocalDate.of(2019, 04, 15);
        LocalDate tprFromDate = null;
        LocalDate tprToDate = null;
        if (shouldIncludeTpr) {
            tprFromDate = LocalDate.of(2019, 03, 25);
            tprToDate = LocalDate.of(2019, 04, 5);
        }
        LocalDate lastUpdated = LocalDate.of(2019, 03, 15);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceListWithMergedTprPrice(validFromDate, validToDate, conditionType, conditionTypeSap, tprFromDate, tprToDate);

        final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  nodeId, lastUpdated);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(salesOrgPriceHierarchy);
        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }


    public static RetailPrice createSinglePriceListMultiUomPrice(final String productId, String nodeId, final LocalDate lastUpdated, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {

        LocalDate startDate = LocalDate.of(2019, 03, 8);
        startDate = startDate.minusDays(99);

        LocalDate validToDate = LocalDate.of(2019, 03, 8).plusDays(2);

        LocalDate lastUpdatedDate = lastUpdated == null ? LocalDate.of(2019, 03, 8) : lastUpdated;
        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createMultiPriceByUnitOfPriceList(validToDate, startDate, conditionType, conditionTypeSap);

        final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  nodeId, lastUpdatedDate);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(salesOrgPriceHierarchy);
        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }

    private static PriceHierarchy createPriceHierarchy(final List<PriceByUnitOfPrice> priceByUnitOfPriceList, String nodeId, final LocalDate lastUpdated) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        if (nodeId.equalsIgnoreCase(BP_SALESORG) || nodeId.equalsIgnoreCase(MAINCHAIN_SALESORG)) {
            priceHierarchy.setLevel(PriceEnums.Level.ORGANISATION);
        } else if (nodeId.equalsIgnoreCase(MIN_SELLPRICE) || nodeId.equalsIgnoreCase(WHOLESALE_NODEID) || nodeId.equalsIgnoreCase(PRICELIST_NODEID)) {
            priceHierarchy.setLevel(PriceEnums.Level.PRICELIST);
        } else if (nodeId.equalsIgnoreCase(STORE_NODE_ID) || nodeId.equalsIgnoreCase(STORE_NODE_ID1) || nodeId.equalsIgnoreCase(STORE_NODE_ID_TPR)) {
            priceHierarchy.setLevel(PriceEnums.Level.STORE);
            priceHierarchy.setSapSiteCode(nodeId);
        }
        Instant instantUpdated = lastUpdated.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
        priceHierarchy.setLastUpdated(instantUpdated);
        priceHierarchy.setLastUpdatedEs(instantUpdated);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchy.setNodeId(nodeId);
        return priceHierarchy;
    }

    public static RetailPrice createTprStorePrice(final String productId, LocalDate validToDate, PriceEnums.ConditionType conditionType, PriceEnums.ConditionTypeSap conditionTypeSap) {

        LocalDate startDate = LocalDate.of(2019, 03, 8);

        startDate = startDate.minusDays(99);

        LocalDate lastUpdated = LocalDate.of(2019, 03, 8);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceListWithTprDetails(validToDate, startDate, conditionType, conditionTypeSap);

        final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, STORE_NODE_ID_TPR, lastUpdated);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(storePriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }
}
