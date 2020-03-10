package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class PriceFactory {


    private static LocalDate validFrom = PriceValues.START_OF_2018;

    private static LocalDate validTo = PriceValues.VALID_TO;

    private static BigDecimal amount = new BigDecimal("23");

    private static String averageAmount = PriceValues.AVERAGE_AMOUNT;

    private static PriceEnums.ConditionType priceTypeCondition = PriceEnums.ConditionType.RETAIL;

    private static final String CURRENCY_EURO = "EUR";

    private static int unitQty = 1;

    private static boolean markdownIndicator;

    private static PriceEnums.ConditionTypeSap conditionTypeSap = PriceEnums.ConditionTypeSap.VKP0;

    private static String promotion;

    private static final String PROMOTION_DEFAULT = "0500033780";

    public static Price buildPricedata() {
        final Price price = new Price();
        price.setProductId("0001");

        return price;
    }

    public static Price buildPricedataKgm(String productId) {
        final Price price = new Price();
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

    public static Price buildPricedataEa(String productId ) {
        final Price price = new Price();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency(CURRENCY_EURO, "LW");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEA = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, Arrays.asList(priceByCurrency));
        price.setPriceHierarchies(Arrays.asList(buildPriceHierarchy(priceByUnitOfPriceKgm, priceByUnitOfPriceEA)));
        return price;
    }

    public static Price buildPricedataWithMultipleLevel(String productId ) {
        final Price price = new Price();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency(CURRENCY_EURO, "LW");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEA = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, Arrays.asList(priceByCurrency));
        price.setPriceHierarchies(buildPriceHierarchies(priceByUnitOfPriceKgm, priceByUnitOfPriceEA));
        return price;
    }

    public static Price buildPricedataLtr(String productId ) {
        final Price price = new Price();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency(CURRENCY_EURO, "LTR");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEA = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.LTR, true, Arrays.asList(priceByCurrency));
        price.setPriceHierarchies(Arrays.asList(buildPriceHierarchy(priceByUnitOfPriceKgm, priceByUnitOfPriceEA)));
        return price;
    }

    public static PriceHierarchy buildPriceHierarchy(final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId("5012068029300");
        priceHierarchy.setLevel(PriceEnums.Level.STORE);
        priceHierarchy.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
        return priceHierarchy;
    }

    public static List<PriceHierarchy> buildPriceHierarchies(final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId("5012068029300");
        priceHierarchy.setLevel(PriceEnums.Level.STORE);
        priceHierarchy.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
        final PriceHierarchy priceHierarchyOrgaznization = new PriceHierarchy();
        priceHierarchyOrgaznization.setNodeId("1000");
        priceHierarchyOrgaznization.setLevel(PriceEnums.Level.ORGANISATION);
        priceHierarchyOrgaznization.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
        final PriceHierarchy priceHierarchyPriceList = new PriceHierarchy();
        priceHierarchyPriceList.setNodeId("21");
        priceHierarchyPriceList.setLevel(PriceEnums.Level.PRICELIST);
        priceHierarchyPriceList.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchyOrgaznization);
        priceHierarchies.add(priceHierarchyPriceList);
        return priceHierarchies;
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
        priceByCurrency.setVka0PriceInfoList(Arrays.asList(build(catchweight)));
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

}
