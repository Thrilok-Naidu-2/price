package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

/**
 * Created by c1987298 on 01/03/2018.
 */
public class Factory {

    private static final String PRICELIST = "PRICELIST";

    private static final String ORGANISATION = "ORGANISATION";

    private static final String BP_SALESORG = "6000";

    private static final String BP_PRICELIST = "21";

    private static final String STORE_NODE_ID = "5526";

    private static final String STORE = "STORE";

    public static List<RetailPrice> buildRetailPriceDataAsList() {

        LocalDate today = LocalDate.now();

        LocalDate historicEndDate = today.minusDays(2);

        LocalDate futureEndDate = today.plusDays(2);
        RetailPrice price1 = createDefaultRetailPrice("10001", futureEndDate);
        RetailPrice price2 = createDefaultRetailPrice("10002", futureEndDate);
        RetailPrice price3 = createDefaultRetailPrice("10003", historicEndDate);

        return asList(price1, price2, price3);

    }

    public static List<Price> buildWholesalePriceDataAsList() {

        LocalDate today = LocalDate.now();

        LocalDate historicEndDate = today.minusDays(2);

        LocalDate futureEndDate = today.plusDays(2);
        Price price1 = createDefaultWholesalePrice("10001", futureEndDate);
        Price price2 = createDefaultWholesalePrice("10002", futureEndDate);
        Price price3 = createDefaultWholesalePrice("10003", historicEndDate);

        return asList(price1, price2, price3);

    }

    public static RetailPrice createDefaultRetailPrice(final String productId, LocalDate validToDate) {

        LocalDate startDate = LocalDate.now();

        startDate = startDate.minusDays(99);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final ArrayList<PriceInfo> priceInfoList = getPriceInfos(validToDate, startDate);
        final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceInfoList, PRICELIST, "5000");
        final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceInfoList, PRICELIST, "20");
        final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceInfoList, STORE, STORE_NODE_ID);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(salesOrgPriceHierarchy);
        priceHierarchies.add(priceListPriceHierarchy);
        priceHierarchies.add(storePriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }

    public static WholesalePrice createDefaultWholesalePrice(final String productId, LocalDate validToDate) {

        LocalDate startDate = LocalDate.now();

        startDate = startDate.minusDays(99);

        final WholesalePrice price = new WholesalePrice();
        price.setProductId(productId);

        final ArrayList<PriceInfo> priceInfoList = getPriceInfos(validToDate, startDate);
        final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceInfoList, ORGANISATION, "5000");
        final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceInfoList, PRICELIST, "20");
        final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceInfoList, STORE, STORE_NODE_ID);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(salesOrgPriceHierarchy);
        priceHierarchies.add(priceListPriceHierarchy);
        priceHierarchies.add(storePriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }

    private static ArrayList<PriceInfo> getPriceInfos(final LocalDate validToDate, final LocalDate startDate) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(startDate);
        priceInfo.setValidTo(validToDate);
        List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
        PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setAmount(new BigDecimal(10090));
        priceByCurrency.setCurrency("GBP");
        priceByCurrencies.add(priceByCurrency);
        priceInfo.setPriceByCurrencyList(priceByCurrencies);
        priceInfo.setPriceTypeCondition("priceTypeIndicator");
        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
        return priceInfoList;
    }

    public static RetailPrice createSalesOrgPriceListPrice(final String productId, LocalDate validToDate, String salesOrg, String priceList) {

        LocalDate startDate = LocalDate.now();

        startDate = startDate.minusDays(99);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);

        final ArrayList<PriceInfo> priceInfoList = getPriceInfos(validToDate, startDate);

        final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceInfoList, ORGANISATION, BP_SALESORG);
        final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceInfoList, PRICELIST, BP_PRICELIST);
        final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceInfoList, STORE, STORE_NODE_ID);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(salesOrgPriceHierarchy);
        priceHierarchies.add(priceListPriceHierarchy);
        priceHierarchies.add(storePriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

        return price;
    }

    private static PriceHierarchy createPriceHierarchy(final ArrayList<PriceInfo> priceInfoList, String level, String nodeId) {
        final PriceHierarchy salesOrgPriceHierarchy = new PriceHierarchy();
        if (nodeId.equalsIgnoreCase(BP_SALESORG)) {
            salesOrgPriceHierarchy.setLevel(ORGANISATION);
        } else if (nodeId.equalsIgnoreCase(BP_PRICELIST)) {
            salesOrgPriceHierarchy.setLevel(PRICELIST);
        } else if (nodeId.equalsIgnoreCase(STORE_NODE_ID)) {
            salesOrgPriceHierarchy.setLevel(STORE);
        }
        salesOrgPriceHierarchy.setPriceInfoList(priceInfoList);
        salesOrgPriceHierarchy.setNodeId(nodeId);
        return salesOrgPriceHierarchy;
    }
}
