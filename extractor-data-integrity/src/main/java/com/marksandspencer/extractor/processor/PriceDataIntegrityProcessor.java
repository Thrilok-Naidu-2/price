package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.price.JsonMetaData;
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

import static java.util.Optional.ofNullable;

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
        List<JsonMetaData> idocsListFromMongo = new ArrayList<>();
        Map<String, String> idocNumberPerSiteInSapMap = new HashMap<>();
        Map<String, String> idocNumberPerNodeIdInMongoMap = new HashMap<>();
        Map<String, Map<String, String>> idocNumberPerUomPerSiteInMongoMap = new HashMap();

        List<JsonMetaData> idocsListFromSap = new ArrayList<>();
        mdInterface.getMdInterfaceItems().stream().forEach(item -> putDataInidocsListFromSap(item, idocsListFromSap));
        mdInterface.getMdInterfaceItems().stream().forEach(item -> idocNumberPerSiteInSapMap.put(item.getiDocNum(), item.getSite()));
        idocsListFromSap.sort(null);
        List<PriceQueryResultSet> priceQueryResultSetListRecon = new ArrayList<>();
        if ( interfaceFilters.contains(mdInterface.getInterfaceName())) {
            priceQueryResultSetListRecon = priceReconRepository.getPriceReconDataUpdatedBetweenDatesQuery(startTime, endTime, idocsListFromSap.stream().map(item -> item.getIdocNumber()).collect(Collectors.toList()));
        }
        if ( ! priceQueryResultSetListRecon.isEmpty()) {
            priceQueryResultSetListRecon.stream().forEach(item -> putDataInidocsListFromMongo(item, idocsListFromMongo));
            if ( idocsListFromMongo.size() != 0 ) {
                idocsListFromMongo.sort(null);
            }

        }
        List<JsonMetaData> missingIdocsInMongo = new ArrayList<>(idocsListFromSap);
        missingIdocsInMongo.removeAll(idocsListFromMongo);
        dataIntegrityResult.setiDocCountInMongo(idocsListFromMongo.size());
        dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));
        dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).collect(Collectors.toList()));
        dataIntegrityResult.setPrcDircCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceDirectCount()));
        dataIntegrityResult.setPriceModifiedCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceModifiedCount()));
        dataIntegrityResult.setSiteNumInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getPricingSiteNum()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setConditionTypeInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getConditionType()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setUomInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getUom()).distinct().collect(Collectors.toList()));
        dataIntegrityResult.setAdditionalIDocsInMongo(null);
        dataIntegrityResult.setMissingMessagesInEs(missingIdocsInMongo);
        priceQueryResultSetListRecon.stream().forEach(result -> putDataIniDocNumberPerSiteNumInMongoMap(result, idocNumberPerNodeIdInMongoMap , idocNumberPerUomPerSiteInMongoMap));
    }

    private void putDataIniDocNumberPerSiteNumInMongoMap(PriceQueryResultSet result, Map<String, String> iDocNumberPerSiteInMongoMap, Map<String, Map<String, String>> iDocNumberPerUomPerSiteInMongoMap) {
        if ( null != result.getIdocNumber() && ! (iDocNumberPerSiteInMongoMap.containsKey(result.getIdocNumber()))) {
            iDocNumberPerSiteInMongoMap.put(result.getIdocNumber(), result.getNodeId().get(0));
        }
    }

    private void putDataInidocsListFromSap(I0882Message.MdInterfaceItem mdInterfaceItem, List<JsonMetaData> idocsListFromSap) {

        mdInterfaceItem.getMdArtticles().stream().forEach( item -> {
            JsonMetaData jsonMetaData = new JsonMetaData();
            jsonMetaData.setIdocNumber(mdInterfaceItem.getiDocNum());
            jsonMetaData.setArticleNumber(ofNullable(item.getArticleNumber()).map(articleNumber -> articleNumber.get(0)).orElse(null));
            idocsListFromSap.add(jsonMetaData); } );

    }

    private void putDataInidocsListFromMongo(PriceQueryResultSet priceQueryResultSet, List<JsonMetaData> idocsListFromMongo) {

        priceQueryResultSet.getProductId().stream().forEach( item -> {
            JsonMetaData jsonMetaData = new JsonMetaData();
            jsonMetaData.setIdocNumber(priceQueryResultSet.getIdocNumber());
            jsonMetaData.setArticleNumber(item);
            idocsListFromMongo.add(jsonMetaData); } );

    }

}
