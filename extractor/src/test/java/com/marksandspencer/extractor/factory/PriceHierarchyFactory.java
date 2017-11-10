package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;
import java.util.List;

public class PriceHierarchyFactory {

    public static List<PriceHierarchy> buildFilteredPriceWithOutletSiteList() {
        final PriceHierarchy priceHierarchy = buildFilteredPriceWithOutletSite();
        return Arrays.asList(priceHierarchy);
    }

    private static PriceHierarchy buildFilteredPriceWithOutletSite() {
        final PriceInfo priceInfo = PriceInfoFactory.buildPriceInfo();

        return new PriceHierarchyBuilder()
                .hierarchyType(Constant.OUTLET)
                .withPriceInfo(priceInfo)
                .build();
    }

}
