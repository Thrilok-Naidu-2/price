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

        System.out.println(priceInfo);
        System.out.println(priceInfo.isMarkdownIndicator());

        tempVkp0PriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
        tempVkp0PriceInfo.setLastUpdated(priceInfo.getLastUpdated());
        tempVkp0PriceInfo.setMessageId(priceInfo.getMessageId());
        tempVkp0PriceInfo.setAmount(priceInfo.getAmount());
        tempVkp0PriceInfo.setConditionType(priceInfo.getConditionType());
        tempVkp0PriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
        tempVkp0PriceInfo.setUnitQty(priceInfo.getUnitQty());
        return tempVkp0PriceInfo;
    }

}
