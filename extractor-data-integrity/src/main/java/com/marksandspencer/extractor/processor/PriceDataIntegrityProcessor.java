package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.extractor.repository.PriceReconRepository;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Qualifier("PriceDataIntegrityProcessor")
public class PriceDataIntegrityProcessor implements DataIntegrityProcessor {


    @Autowired
    PriceReconRepository priceReconRepository;

    @Value("#{'${interfaceFilters}'.split(',')}")
    private List<String> interfaceFilters;



    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public PriceDataIntegrityProcessor(PriceReconRepository priceReconRepository) {
        this.priceReconRepository = priceReconRepository;
    }

    @Override
    public DataIntegrityResult getDataIntegrityResult(I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        final I0882Message.MdArticleStats articleStatus = mdInterface.getMdArticleStatus();
        reconcileIDocDetails(mdInterface, startTime, endTime, dataIntegrityResult);
        return dataIntegrityResult;
    }

    private void reconcileIDocDetails(final I0882Message.MdInterface mdInterface , Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {
        List<String> idocsPresentInSapNotInMongo = new ArrayList<>();
        List<String> idocsPresentInMongoNotInSap = new ArrayList<>();
        List<String> idocsListFromMongo = new ArrayList<>();
        Map<String, String> idocNumberPerSiteInSapMap = new HashMap<>();
        Map<String, String> idocNumberPerNodeIdInMongoMap = new HashMap<>();
        Map<String, Map<String, String>> idocNumberPerUomPerSiteInMongoMap = new HashMap();

        List<String> idocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        mdInterface.getMdInterfaceItems().stream().forEach(item -> idocNumberPerSiteInSapMap.put(item.getiDocNum(), item.getSite()));
        idocsListFromSap.sort(null);
        List<PriceQueryResultSet> priceQueryResultSetListRecon = new ArrayList<>();
        if ( interfaceFilters.contains(mdInterface.getInterfaceName())) {
            priceQueryResultSetListRecon = priceReconRepository.getPriceReconDataUpdatedBetweenDatesQuery(startTime, endTime, idocsListFromSap);
        }
        if ( ! priceQueryResultSetListRecon.isEmpty()) {
            idocsListFromMongo  = priceQueryResultSetListRecon.stream().map(item -> item.getIdocNumber()).filter(value -> value != null).distinct().collect(Collectors.toList());
            if ( idocsListFromMongo.size() != 0 ) {
                idocsListFromMongo.sort(null);
            }

        }
        DataReconciliationHelper.compareSortedLists(idocsListFromSap, idocsListFromMongo, idocsPresentInSapNotInMongo, idocsPresentInMongoNotInSap);
        dataIntegrityResult.setiDocCountInMongo(idocsListFromMongo.size());
        dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));
        dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).collect(Collectors.toList()));
        dataIntegrityResult.setPrcDircCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceDirectCount()));
        dataIntegrityResult.setPriceModifiedCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceModifiedCount()));
        dataIntegrityResult.setSiteNumInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getPricingSiteNum()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setConditionTypeInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getConditionType()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setUomInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getUom()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setAdditionalIDocsInMongo(idocsPresentInMongoNotInSap);
        dataIntegrityResult.setMissingIdocsInEs(idocsPresentInSapNotInMongo);
        priceQueryResultSetListRecon.stream().forEach(result -> putDataIniDocNumberPerSiteNumInMongoMap(result, idocNumberPerNodeIdInMongoMap , idocNumberPerUomPerSiteInMongoMap));
    }

    private void putDataIniDocNumberPerSiteNumInMongoMap(PriceQueryResultSet result, Map<String, String> iDocNumberPerSiteInMongoMap, Map<String, Map<String, String>> iDocNumberPerUomPerSiteInMongoMap) {
        if ( null != result.getIdocNumber() && ! (iDocNumberPerSiteInMongoMap.containsKey(result.getIdocNumber()))) {
            iDocNumberPerSiteInMongoMap.put(result.getIdocNumber(), result.getNodeId().get(0));
        }
    }

}
