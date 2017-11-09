package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.ArrayList;
import java.util.List;

public class PriceHierarchyBuilder {

    private String hierarchyType;

    private List<PriceInfo> priceInfoList = new ArrayList<>();

    public PriceHierarchyBuilder hierarchyType(final String hierarchyType) {
        this.hierarchyType = hierarchyType;
        return this;
    }

    public PriceHierarchyBuilder withPriceInfo(final PriceInfo priceInfo) {
        priceInfoList.add(priceInfo);
        return this;
    }

    public PriceHierarchy build() {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setHierarchyType(hierarchyType);
        priceHierarchy.setPriceInfoList(priceInfoList);

        return priceHierarchy;
    }

}
