package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.extractor.repository.PriceRepository;

import com.marksandspencer.extractor.repository.WholeSalePriceRepository;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;

@Component
@Qualifier("PriceDataIntegrityProcessor")
public class PriceDataIntegrityProcessor implements DataIntegrityProcessor {

    @Autowired
    PriceRepository priceRepository;


    @Autowired
    WholeSalePriceRepository wholeSalePriceRepository;


    public PriceDataIntegrityProcessor(final PriceRepository priceRepository , final WholeSalePriceRepository wholeSalePriceRepository) {
        this.priceRepository = priceRepository;
        this.wholeSalePriceRepository = wholeSalePriceRepository;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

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

        Map<String, Map<String, String>> idocCountPerUomPerSiteInSapMap = new HashMap();
        Map<String, Map<String, Integer>> idocCountPerUomPerSiteInMongoMap = new HashMap();
        Map<String, Map<String, String>> idocNumberPerUomPerSiteInMongoMap = new HashMap();

        mdInterface.getMdPriceStatusList().stream().forEach(item -> putDataInIdocCountPerUomPerSiteMap(item, idocCountPerUomPerSiteInSapMap));

        List<String> idocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        mdInterface.getMdInterfaceItems().stream().forEach(item -> idocNumberPerSiteInSapMap.put(item.getiDocNum(), item.getSite()));
        idocsListFromSap.sort(null);
        List<PriceQueryResultSet> priceQueryResultSetList = new ArrayList<>();
        if ( mdInterface.getInterfaceName().equals(InterfaceType.I0165.value()) || mdInterface.getInterfaceName().equals(InterfaceType.I0020.value())) {
            priceQueryResultSetList = priceRepository.getPriceDataUpdatedBetweenDates(startTime, endTime, idocsListFromSap);
        } else if ( mdInterface.getInterfaceName().equals(InterfaceType.I0036.value())) {
            priceQueryResultSetList = wholeSalePriceRepository.getPriceDataUpdatedBetweenDates(startTime, endTime, idocsListFromSap);
        }
        if ( ! priceQueryResultSetList.isEmpty()) {
            idocsListFromMongo  = priceQueryResultSetList.stream().map(item -> item.getIdocNumber()).filter(value -> value != null).distinct().collect(Collectors.toList());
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
        dataIntegrityResult.setAdditionalIDocsInSap(idocsPresentInSapNotInMongo);
        dataIntegrityResult.setiDocNumberPerSiteInSap(sortByValue(idocNumberPerSiteInSapMap));
        priceQueryResultSetList.stream().forEach(result -> putDataIniDocNumberPerNodeIdInMongoMap(result, idocNumberPerNodeIdInMongoMap , idocNumberPerUomPerSiteInMongoMap));
        dataIntegrityResult.setiDocNumberPerNodeIdInMongo(sortByValue(idocNumberPerNodeIdInMongoMap));
        dataIntegrityResult.setiDocCountPerUomPerSiteInSap(idocCountPerUomPerSiteInSapMap);
        idocCountPerUomPerSiteInMongoMap = getIDocCountPerUomPerSiteInMongoMap(idocNumberPerUomPerSiteInMongoMap, idocCountPerUomPerSiteInMongoMap);
        dataIntegrityResult.setiDocCountPerUomPerNodeIdInMongo(idocCountPerUomPerSiteInMongoMap);

    }

    private Map<String, String> sortByValue(Map<String, String> unSortedMap) {
        Map<String, String> sortedMap = unSortedMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.naturalOrder()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue, LinkedHashMap::new));
        return sortedMap;
    }


    private Map<String, Map<String, Integer>> getIDocCountPerUomPerSiteInMongoMap(Map<String, Map<String, String>> iDocNumberPerUomPerSiteInMongoMap, Map<String, Map<String, Integer>> iDocCountPerUomPerSiteInMongoMap) {
        iDocNumberPerUomPerSiteInMongoMap.forEach((k, v) -> groupByUom(k, v, iDocCountPerUomPerSiteInMongoMap));
        return iDocCountPerUomPerSiteInMongoMap;
    }

    private void groupByUom(String k, Map<String, String> iDocUomMap, Map<String, Map<String, Integer>> iDocCountPerUomPerSiteInMongoMap) {
        Map<String, Integer> iDocCountPerUom = new HashMap<>();
        for ( String uom: iDocUomMap.values() ) {
            if ( iDocCountPerUom.containsKey(uom)) {
                iDocCountPerUom.put(uom, iDocCountPerUom.get(uom) + 1 );
            } else {
                iDocCountPerUom.put(uom, 1);
            }
        }
        iDocCountPerUomPerSiteInMongoMap.put(k, iDocCountPerUom);
    }

    private void putDataInIdocCountPerUomPerSiteMap(I0882Message.MdPriceStats item, Map<String, Map<String, String>> iDocCountPerUomPerSiteMap) {
        Map<String, String> idocCountPerUomMap = new HashMap<>();
        if ( iDocCountPerUomPerSiteMap.containsKey(item.getPricingSiteNum()) ) {
            idocCountPerUomMap = iDocCountPerUomPerSiteMap.get(item.getPricingSiteNum());
            checkForRepeatingUom(item.getUom(), item.getPricingSiteNum(), item.getConditionCount(), iDocCountPerUomPerSiteMap, idocCountPerUomMap);
        } else {
            checkForRepeatingUom(item.getUom(), item.getPricingSiteNum(), item.getConditionCount(), iDocCountPerUomPerSiteMap, idocCountPerUomMap);
        }
    }

    private void checkForRepeatingUom(String uom, String pricingSiteNum, String conditionCount, Map<String, Map<String, String>> iDocCountPerUomPerSiteMap, Map<String, String> iDocCountPerUomMap) {
        int count;
        if ( iDocCountPerUomMap.containsKey(uom)) {
            count = Integer.parseInt(iDocCountPerUomMap.get(uom)) + Integer.parseInt(conditionCount);
        } else {
            count = Integer.parseInt(conditionCount);
        }
        iDocCountPerUomMap.put(uom, String.valueOf(count));
        iDocCountPerUomPerSiteMap.put(pricingSiteNum, iDocCountPerUomMap);
    }

    private void putDataIniDocNumberPerNodeIdInMongoMap(PriceQueryResultSet result, Map<String, String> iDocNumberPerSiteInMongoMap, Map<String, Map<String, String>> iDocNumberPerUomPerSiteInMongoMap) {
        if ( null != result.getIdocNumber() && ! (iDocNumberPerSiteInMongoMap.containsKey(result.getIdocNumber()))) {
            iDocNumberPerSiteInMongoMap.put(result.getIdocNumber(), result.getNodeId());
        }

        Map<String, String> iDocNumberUomMap = new HashMap<>();

        if (iDocNumberPerUomPerSiteInMongoMap.containsKey(result.getNodeId())) {
            iDocNumberUomMap = iDocNumberPerUomPerSiteInMongoMap.get(result.getNodeId());
            iDocNumberUomMap.put(result.getIdocNumber(), result.getUnitOfPrice());
            iDocNumberPerUomPerSiteInMongoMap.put(result.getNodeId(), iDocNumberUomMap);

        } else {
            if ((result.getNodeId() != null && result.getIdocNumber() != null && result.getUnitOfPrice() != null )) {
                iDocNumberUomMap.put(result.getIdocNumber(), result.getUnitOfPrice());
                iDocNumberPerUomPerSiteInMongoMap.put(result.getNodeId(), iDocNumberUomMap);
            }

        }


    }


}
