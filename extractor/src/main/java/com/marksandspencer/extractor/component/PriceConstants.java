package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class PriceConstants {

    private PriceConstants() {}

    public static final Map<String, PriceEnums.ConditionType> conditionTypeMap;

    public static final Map<String, PriceEnums.AssortmentListType> assortmentListTypeMap;


    public static final String CURRENCY_GBP = "GBP";

    public static final String PROMOTION_DEACTIVATION_IND = "X";

    static {
        final Map<String, PriceEnums.ConditionType> conditionType = new HashMap<String, PriceEnums.ConditionType>();
        conditionType.put("VKP0", PriceEnums.ConditionType.RETAIL);
        conditionType.put("VKA0", PriceEnums.ConditionType.TPR);
        conditionType.put("ZMSP", PriceEnums.ConditionType.MinPrice);

        conditionTypeMap = Collections.unmodifiableMap(conditionType);

        final Map<String, PriceEnums.AssortmentListType> assortmentListType = new HashMap<String, PriceEnums.AssortmentListType>();

        assortmentListType.put("A", PriceEnums.AssortmentListType.ClothingAndHome);
        assortmentListType.put("B", PriceEnums.AssortmentListType.Foods);
        assortmentListType.put("C", PriceEnums.AssortmentListType.Outlet);

        assortmentListTypeMap = Collections.unmodifiableMap(assortmentListType);
    }

}