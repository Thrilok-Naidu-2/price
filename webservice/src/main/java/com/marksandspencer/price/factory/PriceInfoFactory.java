package com.marksandspencer.price.factory;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceInfo;

import java.time.LocalDate;

import static com.marksandspencer.price.configuration.Constant.LAST_RETAIL_PRICE_NOT_FOUND;

public class PriceInfoFactory {

    public static PriceInfo createPriceInfo() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setLastRetailPrice(LAST_RETAIL_PRICE_NOT_FOUND);
        return priceInfo;
    }

    public static PriceInfo createPriceInfo2() {
        final PriceInfo priceInfo2 = new PriceInfo();
        priceInfo2.setAmount("10030");
        priceInfo2.setUnitQty(1);
        priceInfo2.setValidFrom(LocalDate.parse("2017-05-08"));
        priceInfo2.setValidTo(LocalDate.parse("2020-05-08"));
        priceInfo2.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo2.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo2.setMarkdownIndicator(false);
        priceInfo2.setLastRetailPrice(LAST_RETAIL_PRICE_NOT_FOUND);
        return priceInfo2;
    }

    public static PriceInfo createPriceInfoZmsp() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
        priceInfo.setConditionType(PriceEnums.ConditionType.MinPrice);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.ZMSP);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setLastRetailPrice(LAST_RETAIL_PRICE_NOT_FOUND);
        return priceInfo;
    }

}
