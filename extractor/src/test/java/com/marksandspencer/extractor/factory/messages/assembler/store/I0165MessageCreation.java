package com.marksandspencer.extractor.factory.messages.assembler.store;


import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class I0165MessageCreation {

    public static final String CURRENCY_EURO = "EUR";

    private static final String FOODS = "B";

    private List<I0165Message.Price> createPrices(final String amount, final String currency, final String quantity) {
        final I0165Message.Price price = new I0165Message.Price();
        price.setSellingPrice(amount);
        price.setConditionPricingUnit(quantity);
        price.setCurrencyCode(currency);
        List<I0165Message.Price> pricesList  = new ArrayList<>();
        pricesList.add(price);
        return pricesList;
    }

    private List<I0165Message.Price> createPricesWithMultipleCurrencies(final String amount, final String currency, final String quantity) {
        final I0165Message.Price price = new I0165Message.Price();
        price.setSellingPrice(amount);
        price.setConditionPricingUnit(quantity);
        price.setCurrencyCode(currency);
        final I0165Message.Price price1 = new I0165Message.Price();
        price1.setSellingPrice(amount);
        price1.setConditionPricingUnit(quantity);
        price1.setCurrencyCode(CURRENCY_EURO);
        List<I0165Message.Price> pricesList  = new ArrayList<>();
        pricesList.add(price);
        pricesList.add(price1);
        return pricesList;
    }

    public List<I0165Message.Promotion> createPromotionList(final List<Map<String, String>> promotionValue) {
        final List<I0165Message.Promotion> promotionList = new ArrayList<>();
        for (Map<String, String> values : promotionValue) {
            final I0165Message.Promotion promotion = new I0165Message.Promotion();
            promotion.setConditionType(values.get("conditionType"));
            promotion.setValidFromDate(values.get("fromDate"));
            promotion.setValidToDate(values.get("toDate"));
            promotion.setPromotion(values.get("promotion"));
            promotion.setPromotionDescription(values.get("promotionDescription"));
            promotion.setTprType(values.get("tprType"));
            promotion.setTprDescription(values.get("tprDescription"));
            promotion.setPromotionDescription(values.get("promotionDescription"));
            promotion.setPromotionDeactivationIndicator(values.get("promotionDeactivationIndicator"));
            promotion.setPrices(createPrices(values.get("amount"), values.get("currencyKey"), values.get("quantity")));
            promotionList.add(promotion);
        }
        return promotionList;
    }

    public List<I0165Message.Promotion> createPromotionListForMultipleCurrencies(final List<Map<String, String>> promotionValue) {
        final List<I0165Message.Promotion> promotionList = new ArrayList<>();
        for (Map<String, String> values : promotionValue) {
            final I0165Message.Promotion promotion = new I0165Message.Promotion();
            promotion.setConditionType(values.get("conditionType"));
            promotion.setValidFromDate(values.get("fromDate"));
            promotion.setValidToDate(values.get("toDate"));
            promotion.setPrices(createPricesWithMultipleCurrencies(values.get("amount"), values.get("currencyKey"), values.get("quantity")));
            promotionList.add(promotion);
        }
        return promotionList;
    }

    public List<I0165Message.Uom>  createUom(final PriceEnums.UnitOfPrice uom, final List<I0165Message.Promotion> promotionList) {
        final List<I0165Message.Uom> uomList = new ArrayList<>();
        final I0165Message.Uom uoms = new I0165Message.Uom();
        uoms.setStdUom(uom.toString());
        uoms.setUomConvDenominator(PriceValues.UOM_CONV_DENOMINATOR);
        uoms.setUomConvNumerator(PriceValues.UOM_CONV_NUMERATOR);
        uoms.setPromotion(promotionList);
        uomList.add(uoms);
        return uomList;
    }

    public List<I0165Message.Article> createArticleList(final String articleNo, final String siteNo, final PriceEnums.UnitOfPrice baseUom, final List<I0165Message.Uom> uomList) {
        final List<I0165Message.Article> assortmentLists = new ArrayList<>();
        final I0165Message.Article articleList = new I0165Message.Article();
        articleList.setArticleNo(articleNo);
        articleList.setSiteNo(siteNo);
        articleList.setBaseUom(baseUom.toString());
        articleList.setUom(uomList);
        articleList.setAssortmentTypeInd(FOODS);
        assortmentLists.add(articleList);
        return assortmentLists;
    }
}
