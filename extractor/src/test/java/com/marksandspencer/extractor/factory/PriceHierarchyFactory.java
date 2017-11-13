package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;

public class PriceHierarchyFactory {
    private static final String HIERARCHY_TYPE_DEFAULT = Constant.MAINCHAIN;



    public static PriceHierarchy buildPriceHierarchy(final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setPriceInfoList(Arrays.asList(priceInfos));
        priceHierarchy.setHierarchyType(HIERARCHY_TYPE_DEFAULT);

        return priceHierarchy;
    }

    public static PriceHierarchy buildPriceHierarchy(final String hierarchyType, final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = buildPriceHierarchy(priceInfos);
        priceHierarchy.setHierarchyType(hierarchyType);

        return priceHierarchy;
    }

    public static PriceHierarchy buildFilteredPriceWithOutletSite() {
        return buildPriceHierarchy(Constant.OUTLET, PriceInfoFactory.buildPriceInfo());
    }

}
