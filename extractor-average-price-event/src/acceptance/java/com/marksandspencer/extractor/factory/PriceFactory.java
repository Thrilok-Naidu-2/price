package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.RetailPrice;
import com.marksandspencer.utils.middleware.domain.BumValuesCache;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class PriceFactory {


    private static LocalDate validFrom = PriceValues.START_OF_2018;

    private static LocalDate validTo = PriceValues.VALID_TO;

    private static String amount = "23";

    private static String averageAmount = PriceValues.AVERAGE_AMOUNT;

    private static PriceEnums.ConditionType priceTypeCondition = PriceEnums.ConditionType.RETAIL;

    private static final String CURRENCY_EURO = "EUR";

    private static int unitQty = Integer.parseInt("1");

    private static boolean markdownIndicator;

    private static PriceEnums.ConditionTypeSap conditionTypeSap = PriceEnums.ConditionTypeSap.VKP0;

    private static String promotion;

    private static final String PROMOTION_DEFAULT = "0500033780";

    public static Price buildPricedata() {
        final Price price = new RetailPrice();
        price.setProductId("0001");

        return price;
    }

    public static RetailPrice buildPricedataKgm(String productId) {
        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency(CURRENCY_EURO, "CW");
        PriceByCurrency priceByCurrencyEa = buildPriceByCurrency(CURRENCY_EURO, "LW");
        PriceByCurrency priceByCurrencyLtr = buildPriceByCurrency(CURRENCY_EURO, "LW");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEa = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, false, Arrays.asList(priceByCurrencyEa));
        final PriceByUnitOfPrice priceByUnitOfPriceLtr = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.LTR, false, Arrays.asList(priceByCurrencyLtr));
        price.setPriceHierarchies(Arrays.asList(buildPriceHierarchy(priceByUnitOfPriceKgm, priceByUnitOfPriceEa, priceByUnitOfPriceLtr)));
        return price;
    }

    public static RetailPrice buildPricedataEa(String productId ) {
        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency(CURRENCY_EURO, "LW");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEA = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, Arrays.asList(priceByCurrency));
        price.setPriceHierarchies(Arrays.asList(buildPriceHierarchy(priceByUnitOfPriceKgm, priceByUnitOfPriceEA)));
        return price;
    }

    public static RetailPrice buildPricedataLtr(String productId ) {
        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency(CURRENCY_EURO, "LTR");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEA = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.LTR, true, Arrays.asList(priceByCurrency));
        price.setPriceHierarchies(Arrays.asList(buildPriceHierarchy(priceByUnitOfPriceKgm, priceByUnitOfPriceEA)));
        return price;
    }

    public static PriceHierarchy buildPriceHierarchy(final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId("1000");
        priceHierarchy.setLevel(PriceEnums.Level.ORGANISATION);
        priceHierarchy.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
        return priceHierarchy;
    }

    public static PriceByUnitOfPrice buildPriceByUnitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice, final boolean active, final List<PriceByCurrency> priceByCurrencyList) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(unitOfPrice);
        priceByUnitOfPrice.setActive(active);
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        return priceByUnitOfPrice;
    }

    public static PriceByCurrency buildPriceByCurrency(final String currency, String catchweight) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setVkp0PriceInfoList(Arrays.asList(build(catchweight)));
        priceByCurrency.setVka0PriceInfoList(Arrays.asList(build("LW")));
        priceByCurrency.setMergedPriceInfoList(Arrays.asList(build(catchweight)));
        return priceByCurrency;
    }

    public static PriceInfo build(String catchWeight) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setAverageAmount("CW".equals(catchWeight) ? averageAmount : null);
        return priceInfo;
    }

    public static List<BumValuesCache> createBuomValuesCache() {

        List<BumValuesCache> buomList = new ArrayList<>();

        BumValuesCache bumValuesCache = new BumValuesCache();
        bumValuesCache.setId("000000000000000001");
        bumValuesCache.setValue("1");
        bumValuesCache.setValue2("1");
        bumValuesCache.setValue3("KGM");

        BumValuesCache bumValuesCache1 = new BumValuesCache();
        bumValuesCache1.setId("000000000000000002");
        bumValuesCache1.setValue("2");
        bumValuesCache1.setValue2("2");
        bumValuesCache1.setValue3("EA");

        BumValuesCache bumValuesCache2 = new BumValuesCache();
        bumValuesCache2.setId("000000000000000003");
        bumValuesCache2.setValue("3");
        bumValuesCache2.setValue2("3");
        bumValuesCache2.setValue3("LTR");


        buomList.add(bumValuesCache);
        buomList.add(bumValuesCache1);
        buomList.add(bumValuesCache2);

        return buomList;
    }
}
