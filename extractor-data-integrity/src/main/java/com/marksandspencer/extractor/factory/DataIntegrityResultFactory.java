package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.helper.price.DataReconciliationHelper;

import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {

    private DataIntegrityResultFactory() {}

    public static List<DataIntegrityResult> createDataIntegrityResultsListForI0020() {

        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<DataIntegrityResult>();
        dataIntegrityResults.add(createDataIntegrityResultForInterface(InterfaceType.I0020, "WBBDLD05", "0000001261206817"));
        dataIntegrityResults.add(createDataIntegrityResultForInterface(InterfaceType.I0020, "WBBDLD05", "0000001261206888"));
        return dataIntegrityResults;

    }

    private static DataIntegrityResult createDataIntegrityResultForInterface(InterfaceType interfaceType, String idocType, String idocNum) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setiDocCountInMongo(1000L);
        dataIntegrityResult.setInterfaceType(interfaceType);
        dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setSourceTransactionId(idocType + "_" + idocNum);
        return dataIntegrityResult;

    }

}
