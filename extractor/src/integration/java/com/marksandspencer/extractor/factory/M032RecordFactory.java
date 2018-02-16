package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.M032;

public class M032RecordFactory {

    private static String id = "1000";

    private static String companyCode = "Z205";

    private static String description = "Retail";

    public static M032.M032Record buildRecord() {
        M032.M032Record record = new M032.M032Record();
        record.setNodeId(id);
        record.setCompanyCode(companyCode);
        record.setDescription(description);

        return record;
    }

}
