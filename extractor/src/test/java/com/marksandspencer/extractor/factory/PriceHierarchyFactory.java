package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;

public class PriceHierarchyFactory {
    private static final String NODE_ID_Z200 = "1000";

    private static final String NODE_ID_Z205 = "05";

    private static final String LEVEL = "PriceList";


    public static PriceHierarchy buildPriceHierarchy(final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setPriceInfoList(Arrays.asList(priceInfos));
        priceHierarchy.setNodeId(NODE_ID_Z200);
        priceHierarchy.setLevel(LEVEL);
        return priceHierarchy;
    }

    public static PriceHierarchy buildPriceHierarchy(final String hierarchyType, final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = buildPriceHierarchy(priceInfos);
        priceHierarchy.setNodeId(hierarchyType);
        return priceHierarchy;
    }

    public static PriceHierarchy buildFilteredPriceWithOutletSite() {
        return buildPriceHierarchy(NODE_ID_Z205, PriceInfoFactory.buildPriceInfo());
    }

    public static PriceHierarchy buildStorePriceHierarchy(final String hierarchyType, final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setPriceInfoList(Arrays.asList(priceInfos));
        priceHierarchy.setNodeId(hierarchyType);
        priceHierarchy.setLevel(Constant.LEVEL_STORE);

        return priceHierarchy;
    }

    public static PriceHierarchy buildWholesalePriceHierarchy(final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setPriceInfoList(Arrays.asList(priceInfos));
        priceHierarchy.setNodeId(NODE_ID_Z205);
        priceHierarchy.setLevel(LEVEL);
        return priceHierarchy;
    }

}
