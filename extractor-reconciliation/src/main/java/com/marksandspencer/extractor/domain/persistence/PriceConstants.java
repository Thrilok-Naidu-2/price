package com.marksandspencer.extractor.domain.persistence;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class PriceConstants {

    private PriceConstants() {}

    public static final Map<String, PriceEnums.AssortmentListType> assortmentListTypeMap;

    static {

        final Map<String, PriceEnums.AssortmentListType> assortmentListType = new HashMap<String, PriceEnums.AssortmentListType>();

        assortmentListType.put("A", PriceEnums.AssortmentListType.ClothingAndHome);
        assortmentListType.put("B", PriceEnums.AssortmentListType.Foods);
        assortmentListType.put("C", PriceEnums.AssortmentListType.Outlet);

        assortmentListTypeMap = Collections.unmodifiableMap(assortmentListType);
    }

}