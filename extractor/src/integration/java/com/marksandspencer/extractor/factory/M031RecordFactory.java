package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.M031;

public class M031RecordFactory {

    private static String ID_PRICELIST = "05";

    private static String SITEID_PRICELIST = "Z205";

    private static String ID_ORGANISATION = "1000";

    private static String SITEID_ORGANISATION = "Z200";

    private static String DESCRIPTION = "Retail";

    public static M031.M031Record buildPriceListRecord() {
        M031.M031Record record = new M031.M031Record();
        record.setPriceListId(ID_PRICELIST);
        record.setSiteId(SITEID_PRICELIST);
        record.setDescription(DESCRIPTION);

        return record;
    }

    public static M031.M031Record buildOrganisationRecord() {
        M031.M031Record record = new M031.M031Record();
        record.setPriceListId(ID_ORGANISATION);
        record.setSiteId(SITEID_ORGANISATION);
        record.setDescription(DESCRIPTION);

        return record;
    }

}
