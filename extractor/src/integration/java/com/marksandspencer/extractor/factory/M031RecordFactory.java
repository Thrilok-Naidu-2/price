package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.M031;

public class M031RecordFactory {

    private M031RecordFactory() {}

    private static String ID_PRICELIST = "05";

    private static String SITEID_PRICELIST = "Z205";

    private static String ID_ORGANISATION = "1000";

    private static String SITEID_ORGANISATION = "Z200";

    private static String DESCRIPTION = "Retail";

    public static M031.M031Record buildPriceListRecord() {
        M031.M031Record m031Record = new M031.M031Record();
        m031Record.setPriceListId(ID_PRICELIST);
        m031Record.setSiteId(SITEID_PRICELIST);
        m031Record.setDescription(DESCRIPTION);

        return m031Record;
    }

    public static M031.M031Record buildOrganisationRecord() {
        M031.M031Record m031Record = new M031.M031Record();
        m031Record.setPriceListId(ID_ORGANISATION);
        m031Record.setSiteId(SITEID_ORGANISATION);
        m031Record.setDescription(DESCRIPTION);

        return m031Record;
    }

}
