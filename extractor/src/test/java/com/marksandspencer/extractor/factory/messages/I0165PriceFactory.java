package com.marksandspencer.extractor.factory.messages;

import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.utils.datetime.InstantUtils;
import com.microsoft.azure.management.appservice.implementation.ProcessModuleInfoInner;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class I0165PriceFactory {
    private static final String PRODUCT_ID_DEFAULT = "000000060121084006";

    private static final String NODE_ID = "0010010010010";

    private static final String MESSAGE_ID = "a6627ad380d611e7a52700001a761956";

    private static final Instant CREATED_TIMESTAMP_DEFAULT = InstantUtils.fromIsoDateTime("2018-01-01T00:00:00Z");

    private static final LocalDate VALID_FROM_DATE_FEB_22 = LocalDate.parse("2018-01-01");

    private static final LocalDate VALID_TO_DATE_FEB_23 = LocalDate.parse("9999-12-31");

    private static final String SAP_SITE_CODE = "2148";

    private static final String CURRENCY = "GBP";

    private static final String PROMO_DESC = "Validate";


    private static int UNIT_QTY = 1;

    public static Price buildPrice() {
        final Price price = new Price();
        price.setCreatedTimeStamp(CREATED_TIMESTAMP_DEFAULT);
        price.setProductId(PRODUCT_ID_DEFAULT);
        price.setPriceHierarchies(buildPriceFromPriceInfo());

        return price;
    }

    private static List<PriceHierarchy> buildPriceFromPriceInfo() {
        List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
        PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildStorePriceHierarchy(SAP_SITE_CODE, NODE_ID, CREATED_TIMESTAMP_DEFAULT, buildPriceByUnitOfPrice());
        priceHierarchyList.add(priceHierarchy);
        return priceHierarchyList;
    }

    private static List<PriceInfo> buildMergedPriceInfoList() {
        List<PriceInfo> priceInfoList = new ArrayList<>();
        PriceInfo priceInfo = new PriceInfo();

        priceInfo.setValidFrom(VALID_FROM_DATE_FEB_22);
        priceInfo.setValidTo(VALID_TO_DATE_FEB_23);
        priceInfo.setConditionType(PriceEnums.ConditionType.TPR);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo.setUnitQty(UNIT_QTY);
        priceInfo.setAmount(new BigDecimal(13.00).setScale(2));
        priceInfo.setReconciliationData(reconciliationDataVka0());
        priceInfo.setPromotion(PriceValues.PROMOTION);
        priceInfo.setPromotionDescription(PROMO_DESC);
        priceInfoList.add(priceInfo);
        priceInfo.setTprType(PriceEnumUtil.parseTprType(PriceValues.TPR_TYPE));
        priceInfo.setTprDescription(PriceEnumUtil.parseTprDescription(PriceValues.TPR_DESC));
        return priceInfoList;
    }


    private static ReconciliationData reconciliationDataVka0() {
        ReconciliationData reconciliationData = new ReconciliationData();

        reconciliationData.setMessageId(MESSAGE_ID);
        reconciliationData.setLastUpdated(CREATED_TIMESTAMP_DEFAULT);
        reconciliationData.setIdocNumber(null);

        return reconciliationData;
    }

    private static List<PriceInfo> buildVka0PriceInfoList() {
        List<PriceInfo> priceInfoList = new ArrayList<>();
        PriceInfo priceInfo = new PriceInfo();

        priceInfo.setValidFrom(VALID_FROM_DATE_FEB_22);
        priceInfo.setValidTo(VALID_TO_DATE_FEB_23);
        priceInfo.setConditionType(PriceEnums.ConditionType.TPR);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
        priceInfo.setUnitQty(UNIT_QTY);
        priceInfo.setAmount(new BigDecimal(13.00).setScale(2));
        priceInfo.setReconciliationData(reconciliationDataVka0());
        priceInfo.setPromotion(PriceValues.PROMOTION);
        priceInfo.setPromotionDescription(PROMO_DESC);
        priceInfo.setTprType(PriceEnumUtil.parseTprType(PriceValues.TPR_TYPE));
        priceInfo.setTprDescription(PriceEnumUtil.parseTprDescription(PriceValues.TPR_DESC));
        priceInfoList.add(priceInfo);

        return priceInfoList;
    }

    private static List<PriceByCurrency> buildPriceByCurrency() {
        List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
        PriceByCurrency priceByCurrency = new PriceByCurrency();

        priceByCurrency.setCurrency(CURRENCY);
        priceByCurrency.setVka0PriceInfoList(buildVka0PriceInfoList());
        priceByCurrency.setMergedPriceInfoList(buildMergedPriceInfoList());

        priceByCurrencyList.add(priceByCurrency);

        return priceByCurrencyList;
    }

    private static PriceByUnitOfPrice buildPriceByUnitOfPrice() {

        PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();

        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
        priceByUnitOfPrice.setPriceByCurrency(buildPriceByCurrency());

        return  priceByUnitOfPrice;
    }

}
