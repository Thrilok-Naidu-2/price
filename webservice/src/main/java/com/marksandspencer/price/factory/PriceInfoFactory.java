package com.marksandspencer.price.factory;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceInfo;

import java.time.LocalDate;



public class PriceInfoFactory {

    public static PriceInfo createPriceInfo() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setFoodsLastRetailPrice("20");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion(null);
        return priceInfo;
    }

    public static PriceInfo createPriceInfo2() {
        final PriceInfo priceInfo2 = new PriceInfo();
        priceInfo2.setAmount("10030");
        priceInfo2.setFoodsLastRetailPrice("20");
        priceInfo2.setUnitQty(1);
        priceInfo2.setValidFrom(LocalDate.parse("2017-05-08"));
        priceInfo2.setValidTo(LocalDate.parse("2020-05-08"));
        priceInfo2.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo2.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo2.setMarkdownIndicator(false);
        priceInfo2.setPromotion(null);
        return priceInfo2;
    }

    public static PriceInfo createPromotionalPriceInfo() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setFoodsLastRetailPrice("20");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion("0500033780");
        priceInfo.setAverageAmount("120.3");
        return priceInfo;
    }

    public static PriceInfo createTprPriceInfo() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setFoodsLastRetailPrice("20");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2025-05-08"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion("0500033780");
        priceInfo.setAverageAmount("120.3");
        priceInfo.setTprType(PriceEnums.TprType.TPR_0004);
        priceInfo.setTprDescription(PriceEnums.TprDescription.EXTRA_FREE);
        priceInfo.setPromotionDescription("PromotionDescription");
        return priceInfo;
    }

    public static PriceInfo createPriceInfoZmsp() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setFoodsLastRetailPrice("20");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
        priceInfo.setConditionType(PriceEnums.ConditionType.MinPrice);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.ZMSP);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion(null);
        return priceInfo;
    }

}
