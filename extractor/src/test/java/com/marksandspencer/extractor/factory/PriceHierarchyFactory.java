package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;

public class PriceHierarchyFactory {

    public static PriceHierarchy buildPriceHierarchy(final String type, final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setHierarchyType(type);
        priceHierarchy.setPriceInfoList(Arrays.asList(priceInfos));

        return priceHierarchy;
    }

}
