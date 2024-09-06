package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PriceHierarchyFactory {

    private static final String NODE_ID_Z200 = "1000";

    private static final String NODE_ID_Z205 = "05";

    private static final String NODE_ID_Z4A9 = "A9";

    private static final String NODE_ID_Z531 = "31";

    private static final PriceEnums.UnitOfPrice UNIT_OF_PRICE = PriceEnums.UnitOfPrice.EA;

    private static final boolean IS_ACTIVE_PRICE = true;

    public static PriceHierarchy buildPriceHierarchy(final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(NODE_ID_Z200);
        priceHierarchy.setLastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        priceHierarchy.setLevel(PriceEnums.Level.ORGANISATION);
        priceHierarchy.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
        return priceHierarchy;
    }

    public static PriceHierarchy buildPriceHierarchy(final String nodeId, final Instant lastUpdated, final PriceEnums.Level level, final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        final PriceHierarchy priceHierarchy = buildPriceHierarchy(pricesByUnitOfPrice);
        priceHierarchy.setNodeId(nodeId);
        priceHierarchy.setLastUpdated(lastUpdated);
        priceHierarchy.setLastUpdatedEs(Instant.now());
        priceHierarchy.setLevel(level);
        return priceHierarchy;
    }

    public static PriceHierarchy buildPriceHierarchy(final String hierarchyType, final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        final PriceHierarchy priceHierarchy = buildPriceHierarchy(pricesByUnitOfPrice);
        priceHierarchy.setNodeId(hierarchyType);
        priceHierarchy.setLastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
        return priceHierarchy;
    }

    public static PriceHierarchy buildStorePriceHierarchy(final String nodeId, final String gln, final Instant lastUpdated, final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        final PriceHierarchy priceHierarchy = buildPriceHierarchy(pricesByUnitOfPrice);
        priceHierarchy.setNodeId(gln);
        priceHierarchy.setLastUpdated(lastUpdated);
        priceHierarchy.setLevel(PriceEnums.Level.STORE);
        priceHierarchy.setSapSiteCode(nodeId);
        priceHierarchy.setLastUpdatedEs(Instant.now());
        return priceHierarchy;
    }

    public static PriceHierarchy buildStorePriceHierarchy(final String hierarchyType, final String gln, final Instant lastUpdated, final PriceInfo... priceInfos) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(priceInfos);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        final PriceHierarchy storePriceHierarchy =  buildPriceHierarchy(hierarchyType, lastUpdated, PriceEnums.Level.STORE, priceByUnitOfPrice);
        storePriceHierarchy.setSapSiteCode(hierarchyType);
        storePriceHierarchy.setNodeId(gln);
        storePriceHierarchy.setLastUpdatedEs(Instant.now());
        return storePriceHierarchy;

    }

    public static PriceHierarchy buildStorePriceHierarchyWithDeactivatedTpr(final String hierarchyType, final String gln, final Instant lastUpdated, final List<PriceInfo> priceInfos, List<PriceInfo> deactivatedTprs) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildStorePriceByCurrencyWithDeactivatedTpr(priceInfos, deactivatedTprs);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        final PriceHierarchy storePriceHierarchy =  buildPriceHierarchy(hierarchyType, lastUpdated, PriceEnums.Level.STORE, priceByUnitOfPrice);
        storePriceHierarchy.setSapSiteCode(hierarchyType);
        storePriceHierarchy.setNodeId(gln);
        return storePriceHierarchy;

    }



    public static PriceHierarchy buildFilteredPriceWithOutletSite() {
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, PriceByCurrencyFactory.buildPriceByCurrency(PriceInfoFactoryBuilder.buildPriceInfo()));
        return buildPriceHierarchy(NODE_ID_Z205, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchyForVka0(final String nodeId, final Instant lastUpdated, final PriceInfo... priceInfos) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(priceInfos);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(nodeId, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchyForVka0(final Instant lastUpdated, final PriceInfo... priceInfos) {
        return buildPriceListPriceHierarchyForVka0(NODE_ID_Z205, lastUpdated, priceInfos);
    }

    public static PriceHierarchy buildPriceListPriceHierarchy(final String nodeId, final Instant lastUpdated, final PriceInfo... priceInfos) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfos);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(nodeId, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchy(final Instant lastUpdated, final PriceInfo... priceInfos) {
        return buildPriceListPriceHierarchy(NODE_ID_Z205, lastUpdated, priceInfos);
    }

    public static PriceHierarchy buildPriceListPriceHierarchy(final Instant lastUpdated, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z205, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchy(final String nodeId, final Instant lastUpdated, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(nodeId, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchyForZmsp(final Instant lastUpdated, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z4A9, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchyWithoutMergedPriceInfo(final String nodeId, final Instant lastUpdated, final PriceInfo... priceInfos) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(priceInfos);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(nodeId, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchyWithoutMergedPriceInfo(final Instant lastUpdated, final PriceInfo... priceInfos) {
        return buildPriceListPriceHierarchyWithoutMergedPriceInfo(NODE_ID_Z205, lastUpdated, priceInfos);
    }

    public static PriceHierarchy buildPriceListPriceHierarchyWithCurrentAndFutureDates() {
        return PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                new PriceInfoBuilder()
                        .validTo(PriceValues.END_OF_2018)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                        .messageId(PriceValues.MESSAGE_ID_2019)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                        .messageId(PriceValues.MESSAGE_ID_2019)
                        .build()
        );
    }

    public static PriceHierarchy buildPriceListPriceHierarchyWithCurrentAndFutureDatesWithoutMergedPriceInfo() {
        return PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(PriceValues.CREATED_TIMESTAMP_START_OF_2019,
                new PriceInfoBuilder()
                        .validTo(PriceValues.END_OF_2018)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                        .messageId(PriceValues.MESSAGE_ID_2019)
                        .build(),
                new PriceInfoBuilder()
                        .validFrom(PriceValues.START_OF_2019)
                        .lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
                        .messageId(PriceValues.MESSAGE_ID_2019)
                        .build()
        );
    }

    public static PriceHierarchy buildWholesalePriceListPriceHierarchy(final Instant lastUpdated, final PriceInfo... priceInfos) {
        return buildPriceListPriceHierarchy(NODE_ID_Z531, lastUpdated, priceInfos);
    }

    public static PriceHierarchy buildStorePriceHierarchyWithoutMergedPriceInfo(final String nodeId, final String gln, final Instant lastUpdated, final PriceInfo... priceInfos) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(priceInfos);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildStorePriceHierarchy(nodeId, gln, lastUpdated, priceByUnitOfPrice);

    }

    public static PriceHierarchy buildStorePriceHierarchyNoMergedPriceInfoWithDeactTpr(final String nodeId, final String gln, final Instant lastUpdated, final List<PriceInfo> priceInfoList, List<PriceInfo> deactivatedTprs) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildCurrencyForStoreWithDeactIndAndNoMergedInfo(PriceValues.CURRENCY, priceInfoList, deactivatedTprs);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildStorePriceHierarchy(nodeId, gln, lastUpdated, priceByUnitOfPrice);
    }


    public static PriceHierarchy buildOrganisationPriceHierarchy(final Instant lastUpdated, final PriceInfo... priceInfos) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfos);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildOrgPriceHierarchyWithDeactivatedTpr(final Instant lastUpdated, final List<PriceInfo> priceInfos, final List<PriceInfo> deactivatedTprList) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithDeactivatedTpr(priceInfos, deactivatedTprList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildOrgPriceHierarchyWithDeactivatedTprAndTpr(final Instant lastUpdated, final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList, final List<PriceInfo> deactivatedTprList) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithDeactivatedTprAndTpr(vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList, deactivatedTprList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierarchyWithDeactivatedTpr(final Instant lastUpdated, final List<PriceInfo> priceInfos, final List<PriceInfo> deactivatedTprList) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithDeactivatedTpr(priceInfos, deactivatedTprList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z205, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceListPriceHierWithDeactTprAndNoMerged(final Instant lastUpdated, final List<PriceInfo> priceInfos, final List<PriceInfo> deactivatedTprList) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithDeactivatedTprNoMerged(PriceValues.CURRENCY, priceInfos, new ArrayList<>(), deactivatedTprList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z205, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildOrganisationPriceHierarchyWithoutMergedPriceInfo(final Instant lastUpdated, final PriceInfo... priceInfos) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(priceInfos);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildMulticurrencyOrganisationPriceHierarchy(final Instant lastUpdated, final String extraCurrency, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
        final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY, priceInfoList);
        final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, gbpPriceByCurrency, alternateCurrencyPriceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildMixedUpCurrenciesWithVka0(final Instant lastUpdated, PriceByCurrency gbpPriceByCurrency, PriceByCurrency eurPriceByCurrency) {
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, eurPriceByCurrency, gbpPriceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildMixedCurrencies(final Instant lastUpdated, final String extraCurrency, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
        final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY, priceInfoList);
        final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, alternateCurrencyPriceByCurrency, gbpPriceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildMixedCurrenciesWithExistingPriceInGbp(final Instant lastUpdated, final String extraCurrency, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
        final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY, priceInfoList);
        final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, gbpPriceByCurrency, alternateCurrencyPriceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceWithMultipleCurrencyAndSingleExistingCurrencyHierarchy(final Instant lastUpdated, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
        final PriceByCurrency euroPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY_EUR, priceInfoList);
        final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY, alternateCurrencyPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, alternateCurrencyPriceByCurrency, euroPriceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildPriceWithSingleCurrencyAndMultipleExistingCurrenciesHierarchy(final Instant lastUpdated, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
        final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY, priceInfoList);
        final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY_EUR, alternateCurrencyPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, alternateCurrencyPriceByCurrency, gbpPriceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildMulticurrencyOrganisationPriceHierarchyWithoutMergedPriceInfo(final Instant lastUpdated, final String extraCurrency, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
        final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(PriceValues.CURRENCY, priceInfoList);
        final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(extraCurrency, alternateCurrencyPriceInfoList);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, gbpPriceByCurrency, alternateCurrencyPriceByCurrency);
        return buildPriceHierarchy(NODE_ID_Z200, lastUpdated, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
    }

    private static PriceByCurrency mapPriceInfoListToPriceByCurrencyList(final String currency, final List<PriceInfo> priceInfoList) {
        return PriceByCurrencyFactory.buildPriceByCurrency(currency, priceInfoList);
    }

    public static PriceHierarchy buildMulticurrencyPriceListPriceHierarchy(final Instant lastUpdated, final String extraCurrency, final PriceInfo priceInfo, final PriceInfo alternateCurrencyPriceInfo) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfo);
        final PriceByCurrency priceBySecondCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfo);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency, priceBySecondCurrency);
        return buildPriceHierarchy(NODE_ID_Z205, lastUpdated, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildMulticurrencyStorePriceHierarchy(final String hierarchyType, final Instant lastUpdated, final String extraCurrency, final PriceInfo priceInfo, final PriceInfo alternateCurrencyPriceInfo) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfo);
        final PriceByCurrency priceBySecondCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfo);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency, priceBySecondCurrency);
        return buildPriceHierarchy(hierarchyType, lastUpdated, PriceEnums.Level.STORE, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildMulticurrencyStorePriceHierarchyWithVkA0(final String hierarchyType, final String gln, final Instant lastUpdated, final String extraCurrency, final PriceInfo priceInfo, final PriceInfo alternateCurrencyPriceInfo) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(priceInfo);
        final PriceByCurrency priceBySecondCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(extraCurrency, alternateCurrencyPriceInfo);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency, priceBySecondCurrency);
        return buildStorePriceHierarchy(hierarchyType, gln, lastUpdated, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildTprStorePrice(final String hierarchyType, final String gln, final Instant lastUpdated, final PriceInfo priceInfo) {
        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(priceInfo);
        final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
        return buildStorePriceHierarchy(hierarchyType, gln, lastUpdated, priceByUnitOfPrice);
    }

    public static PriceHierarchy buildNonContiguousPriceHierarchy() {

        final PriceInfo vka0PriceInfo1 = buildVka0PriceInfo(PriceValues.START_OF_2016, PriceValues.END_OF_2016);

        final PriceInfo vka0PriceInfo2 = buildVka0PriceInfo(PriceValues.START_OF_2018, PriceValues.END_OF_2018);

        final PriceInfo vkp0PriceInfo1 = buildPastPriceInfo();

        final PriceInfo vkp0PriceInfo2 = buildCurrentPriceInfo();

        final List<PriceInfo> vka0PriceInfoList = Arrays.asList(vka0PriceInfo1, vka0PriceInfo2);
        final List<PriceInfo> vkp0PriceInfoList = Arrays.asList(vkp0PriceInfo1, vkp0PriceInfo2);

        return PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                null
        );


    }

    public static PriceInfo buildVka0PriceInfo(final LocalDate startDate, final LocalDate endDate) {
        return new PriceInfoBuilder()
                .isTpr()
                .validFrom(startDate)
                .validTo(endDate)
                .build();
    }

    public static PriceInfo buildCurrentPriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .build();
    }

    public static PriceInfo buildPastPriceInfo() {
        return new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_TIME)
                .build();
    }

    public static PriceHierarchy buildOverlappingPrice() {
        return buildOverlappingPriceHierarchy();
    }

    private static PriceHierarchy buildOverlappingPriceHierarchy() {
        List<PriceInfo> vka0PriceInfoList = buildOverlappingVka0Layer();
        List<PriceInfo> vkp0PriceInfoList = buildOverlappingVkp0Layer();

        return PriceHierarchyFactory.buildPriceListPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018,
                vkp0PriceInfoList,
                vka0PriceInfoList,
                null
        );

    }

    public static List<PriceInfo> buildOverlappingVka0Layer() {
        PriceInfo vka0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2017)
                .isTpr()
                .build();

        PriceInfo vka0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2018)
                .isTpr()
                .build();

        return Arrays.asList(vka0PriceInfo1, vka0PriceInfo2);
    }

    public static List<PriceInfo> buildOverlappingVkp0Layer() {
        PriceInfo vkp0PriceInfo1 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2019)
                .build();

        PriceInfo vkp0PriceInfo2 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .validTo(PriceValues.END_OF_2020)
                .build();
        PriceInfo vkp0PriceInfo3 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2017)
                .build();

        return Arrays.asList(vkp0PriceInfo1, vkp0PriceInfo2, vkp0PriceInfo3);
    }

    public static PriceInfo buildPrice(LocalDate validFrom, LocalDate validTo) {
        return new PriceInfoBuilder()
                .validFrom(validFrom)
                .validTo(validTo)
                .build();
    }


}
