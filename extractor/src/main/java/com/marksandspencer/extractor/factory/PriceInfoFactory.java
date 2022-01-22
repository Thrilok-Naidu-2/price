package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.time.LocalDate;

public class PriceInfoFactory {

    //TODO to create common logic

    public static PriceInfo createPriceInfo(final PriceInfo priceInfo, final LocalDate fromDate, final LocalDate toDate) {
        PriceInfo tempVkp0PriceInfo = new PriceInfo();
        if (fromDate != null) {
            tempVkp0PriceInfo.setValidFrom(fromDate);
        } else {
            tempVkp0PriceInfo.setValidFrom(priceInfo.getValidFrom());
        }
        if (toDate != null) {
            tempVkp0PriceInfo.setValidTo(toDate);
        } else {
            tempVkp0PriceInfo.setValidTo(priceInfo.getValidTo());
        }

        tempVkp0PriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
        tempVkp0PriceInfo.setReconciliationData(priceInfo.getReconciliationData());
        tempVkp0PriceInfo.setAmount(priceInfo.getAmount());
        tempVkp0PriceInfo.setConditionType(priceInfo.getConditionType());
        tempVkp0PriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
        tempVkp0PriceInfo.setUnitQty(priceInfo.getUnitQty());
        tempVkp0PriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
        tempVkp0PriceInfo.setPromotion(priceInfo.getPromotion());
        tempVkp0PriceInfo.setTprType(priceInfo.getTprType());
        tempVkp0PriceInfo.setTprDescription(priceInfo.getTprDescription());
        tempVkp0PriceInfo.setAverageAmount(priceInfo.getAverageAmount());
        tempVkp0PriceInfo.setFoodsLastRetailPrice(priceInfo.getFoodsLastRetailPrice());
        return tempVkp0PriceInfo;
    }

    public static PriceInfo createPriceInfoForDeactivatedTprs(final PriceInfo priceInfo, final LocalDate fromDate, final LocalDate toDate) {
        PriceInfo tempVkp0PriceInfo = new PriceInfo();
        if (fromDate != null) {
            tempVkp0PriceInfo.setValidFrom(fromDate);
        } else {
            tempVkp0PriceInfo.setValidFrom(priceInfo.getValidFrom());
        }
        if (toDate != null) {
            tempVkp0PriceInfo.setValidTo(toDate);
        } else {
            tempVkp0PriceInfo.setValidTo(priceInfo.getValidTo());
        }

        tempVkp0PriceInfo.setReconciliationData(priceInfo.getReconciliationData());
        tempVkp0PriceInfo.setAmount(priceInfo.getAmount());
        tempVkp0PriceInfo.setUnitQty(priceInfo.getUnitQty());
        tempVkp0PriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
        tempVkp0PriceInfo.setPromotion(priceInfo.getPromotion());
        tempVkp0PriceInfo.setTprType(priceInfo.getTprType());
        tempVkp0PriceInfo.setTprDescription(priceInfo.getTprDescription());
        return tempVkp0PriceInfo;
    }

}
