package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.M032;

public class M032RecordFactory {

    private M032RecordFactory() {}

    private static String id = "1000";

    private static String companyCode = "Z205";

    private static String description = "Retail";

    public static M032.M032Record buildRecord() {
        M032.M032Record m032Record = new M032.M032Record();
        m032Record.setNodeId(id);
        m032Record.setCompanyCode(companyCode);
        m032Record.setDescription(description);

        return m032Record;
    }

}
