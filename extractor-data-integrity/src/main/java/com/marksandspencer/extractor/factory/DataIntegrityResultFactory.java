package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;
import com.marksandspencer.helper.price.DataReconciliationHelper;


import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {
	public static List<DataIntegrityResult> createDataIntegrityResultsListForI0016() {

		List<DataIntegrityResult> dataIntegrityResults = new ArrayList<DataIntegrityResult>();
		dataIntegrityResults.add(createDataIntegrityResultForInterface(InterfaceType.I0016, "ZMDB_ARTMAS05", "0000001261199301"));
		dataIntegrityResults.add(createDataIntegrityResultForInterface(InterfaceType.I0016, "ZMDB_ARTMAS05", "0000001261199302"));
		return dataIntegrityResults;

	}

	private static DataIntegrityResult createDataIntegrityResultForInterface(InterfaceType interfaceType, String iDocType, String idocNum) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		dataIntegrityResult.setiDocCountInMongo(1000L);
		dataIntegrityResult.setInterfaceType(interfaceType);
		dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setSourceTransactionId(iDocType + "_" + idocNum);
		return dataIntegrityResult;

	}

	public static List<SourceTransactionIdCount> getSourceTransactionIdCounts() {

		List<SourceTransactionIdCount> sourceTransactionIdCounts = new ArrayList<>();
		SourceTransactionIdCount obj = new SourceTransactionIdCount();
		obj.setTotal(1);
		obj.setSourceTransactionId("0000001260934283");
		sourceTransactionIdCounts.add(obj);

		obj = new SourceTransactionIdCount();
		obj.setTotal(1);
		obj.setSourceTransactionId("0000001260934292");
		sourceTransactionIdCounts.add(obj);

		obj = new SourceTransactionIdCount();
		obj.setTotal(2);
		obj.setSourceTransactionId("0000001260934293");
		sourceTransactionIdCounts.add(obj);

		obj = new SourceTransactionIdCount();
		obj.setTotal(2);
		obj.setSourceTransactionId("0000001261199301");
		sourceTransactionIdCounts.add(obj);

		return sourceTransactionIdCounts;

	}
}
