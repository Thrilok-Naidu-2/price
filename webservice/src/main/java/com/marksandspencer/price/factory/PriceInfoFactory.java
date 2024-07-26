package com.marksandspencer.price.factory;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceInfo;

import java.time.LocalDate;

public class PriceInfoFactory {

    private PriceInfoFactory() {}

    public static final String AMOUNT = "10000";

    public static final String VALID_FROM_DATE = "2017-04-08";

    public static final String VALID_FROM_DATE_1 = "2017-05-08";

    public static final String VALID_TO_DATE = "2017-05-08";

    public static final String PROMO_ID = "0500033780";

    public static final String AVG_AMNT = "120.3";

    public static PriceInfo createPriceInfo() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(AMOUNT);
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse(VALID_FROM_DATE));
        priceInfo.setValidTo(LocalDate.parse(VALID_TO_DATE));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion(null);
        return priceInfo;
    }

    public static PriceInfo createPriceInfoWithValidToMatchingToday() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(AMOUNT);
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2017-05-09"));
        priceInfo.setValidTo(LocalDate.now());
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion(null);
        return priceInfo;
    }

    public static PriceInfo createPriceInfo2() {
        final PriceInfo priceInfo2 = new PriceInfo();
        priceInfo2.setAmount("10030");
        priceInfo2.setUnitQty(1);
        priceInfo2.setValidFrom(LocalDate.parse(VALID_FROM_DATE_1));
        priceInfo2.setValidTo(LocalDate.parse("2020-05-08"));
        priceInfo2.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo2.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo2.setMarkdownIndicator(false);
        priceInfo2.setPromotion(null);
        return priceInfo2;
    }

    public static PriceInfo createPromotionalPriceInfo() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(AMOUNT);
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse(VALID_FROM_DATE));
        priceInfo.setValidTo(LocalDate.parse(VALID_TO_DATE));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion(PROMO_ID);
        priceInfo.setAverageAmount(AVG_AMNT);
        return priceInfo;
    }

    public static PriceInfo createTprPriceInfo() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(AMOUNT);
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse(VALID_FROM_DATE));
        priceInfo.setValidTo(LocalDate.parse(VALID_TO_DATE));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion(PROMO_ID);
        priceInfo.setAverageAmount(AVG_AMNT);
        priceInfo.setTprType("0004");
        priceInfo.setTprDescription("ExtraFree");
        priceInfo.setPromotionDescription("PromotionDescription");
        return priceInfo;
    }

    public static PriceInfo createPriceInfoZmsp() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(AMOUNT);
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse(VALID_FROM_DATE));
        priceInfo.setValidTo(LocalDate.parse(VALID_TO_DATE));
        priceInfo.setConditionType(PriceEnums.ConditionType.MinPrice);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.ZMSP);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setPromotion(null);
        return priceInfo;
    }

    public static PriceInfo createFoodsLastRetailPriceInfo() {
        final PriceInfo priceInfo3 = new PriceInfo();
        priceInfo3.setAmount("10030");
        priceInfo3.setUnitQty(1);
        priceInfo3.setValidFrom(LocalDate.parse("2018-04-08"));
        priceInfo3.setValidTo(LocalDate.parse("2025-05-08"));
        priceInfo3.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo3.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo3.setMarkdownIndicator(false);
        priceInfo3.setPromotion(PROMO_ID);
        priceInfo3.setAverageAmount(AVG_AMNT);
        priceInfo3.setTprType("0004");
        priceInfo3.setTprDescription("ExtraFree");
        priceInfo3.setFoodsLastRetailPrice("20");
        priceInfo3.setPromotionDescription("PromotionDescription");
        return priceInfo3;
    }

}
