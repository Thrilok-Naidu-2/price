package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;

public class PriceHierarchyFactory {

    private static final String NODE_ID_Z541 = "41";

    private static final String NODE_ID_Z531 = "31";



    private static final String LEVEL = "PRICELIST";


    public static PriceHierarchy buildPriceHierarchy(final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setPriceInfoList(Arrays.asList(priceInfos));
        priceHierarchy.setNodeId(NODE_ID_Z531);
        priceHierarchy.setLevel(LEVEL);
        return priceHierarchy;
    }

    public static PriceHierarchy buildPriceHierarchy(final String hierarchyType, final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = buildPriceHierarchy(priceInfos);
        priceHierarchy.setNodeId(hierarchyType);
        return priceHierarchy;
    }

    public static PriceHierarchy buildFilteredPriceWithDifferentHierarchy() {
        return buildPriceHierarchy(NODE_ID_Z541, PriceInfoFactory.buildPriceInfo());
    }


}
