package com.marksandspencer.processor.factory;

import com.marksandspencer.processor.domain.persistence.PriceEnums;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.processor.domain.persistence.PriceInfo;

import java.util.Arrays;

public class PriceHierarchyFactory {
    private static final String NODE_ID_Z200 = "1000";

    private static final String NODE_ID_Z205 = "05";

    public static PriceHierarchy buildPriceHierarchy(final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(NODE_ID_Z205);
        priceHierarchy.setLevel(PriceEnums.Level.PRICELIST);
        priceHierarchy.setPriceInfoList(Arrays.asList(priceInfos));
        return priceHierarchy;
    }

    private static PriceHierarchy buildPriceHierarchy(final String nodeId, final PriceEnums.Level level, final PriceInfo... priceInfos) {
        final PriceHierarchy priceHierarchy = buildPriceHierarchy(priceInfos);
        priceHierarchy.setNodeId(nodeId);
        priceHierarchy.setLevel(level);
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

    public static PriceHierarchy buildPriceListPriceHierarchy(final PriceInfo... priceInfos) {
        return buildPriceHierarchy(NODE_ID_Z205, PriceEnums.Level.PRICELIST, priceInfos);
    }

    public static PriceHierarchy buildStorePriceHierarchy(final String hierarchyType, final PriceInfo... priceInfos) {
        return buildPriceHierarchy(hierarchyType, PriceEnums.Level.STORE, priceInfos);

    }

    public static PriceHierarchy buildOrganisationPriceHierarchy(final PriceInfo... priceInfos) {
        return buildPriceHierarchy(NODE_ID_Z200,  PriceEnums.Level.ORGANISATION, priceInfos);

    }

}
