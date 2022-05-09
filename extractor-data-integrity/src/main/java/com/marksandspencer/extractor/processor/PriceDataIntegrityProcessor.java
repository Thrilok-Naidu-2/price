package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.price.Assortment;
import com.marksandspencer.extractor.domain.persistence.price.EventsReconData;
import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.domain.persistence.price.JsonMetaData;
import com.marksandspencer.extractor.domain.projection.FilteredEventsQueryResultSet;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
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
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Component
@Qualifier("PriceDataIntegrityProcessor")
public class PriceDataIntegrityProcessor implements DataIntegrityProcessor {


    public static final String PRODUCT_MISSING_PRICE_INFO = "Product missing price info";

    public static final String NO_ACTIVE_UOM = "No active uom";

    @Autowired
    PriceReconRepository priceReconRepository;

    @Autowired
    FilteredPriceEventsRepository filteredPriceEventsRepository;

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
        System.out.println("before invoking reconcile");
        reconcileIDocDetails(mdInterface, startTime, endTime, dataIntegrityResult);
        return dataIntegrityResult;
    }

    @Override
    public DataIntegrityResult getDataIntegrityJsonResult(I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        final I0882Message.MdArticleStats articleStatus = mdInterface.getMdArticleStatus();
        reconcileJsonIDocDetails(mdInterface, startTime, endTime, dataIntegrityResult);
        return dataIntegrityResult;
    }

    private void reconcileJsonIDocDetails(final I0882Message.MdInterface mdInterface , Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {
        List<JsonMetaData> idocsListFromMongo = new ArrayList<>();
        List<JsonMetaData> idocsListFromSap = new ArrayList<>();
        mdInterface.getMdInterfaceItems().stream().forEach(item -> putDataInidocsListFromSap(item, idocsListFromSap));
        List<PriceQueryResultSet> priceQueryResultSetListRecon = new ArrayList<>();
        if ( interfaceFilters.contains(mdInterface.getInterfaceName())) {
            priceQueryResultSetListRecon = priceReconRepository.getPriceReconDataUpdatedBetweenDatesQuery(startTime, endTime, idocsListFromSap.stream().map(item -> item.getIdocNumber()).collect(Collectors.toList()));
        }
        if ( ! priceQueryResultSetListRecon.isEmpty()) {
            priceQueryResultSetListRecon.stream().forEach(item -> putDataInidocsListFromMongo(item, idocsListFromMongo));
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
        dataIntegrityResult.setMissingMessagesInEs(missingIdocsInMongo.stream().map(item -> item.getIdocNumber()).collect(Collectors.toList()));
    }

    private void putDataInidocsListFromSap(I0882Message.MdInterfaceItem mdInterfaceItem, List<JsonMetaData> idocsListFromSap) {
        if ( mdInterfaceItem != null) {
            JsonMetaData jsonMetaData = new JsonMetaData();
            jsonMetaData.setIdocNumber(mdInterfaceItem.getiDocNum());
            jsonMetaData.setArticleNumber(mdInterfaceItem.getArticleNumber());
            idocsListFromSap.add(jsonMetaData);
        }
    }

    private void putDataInidocsListFromMongo(PriceQueryResultSet priceQueryResultSet, List<JsonMetaData> idocsListFromMongo) {
        if ( priceQueryResultSet != null) {
            JsonMetaData jsonMetaData = new JsonMetaData();
            jsonMetaData.setIdocNumber(priceQueryResultSet.getIdocNumber());
            idocsListFromMongo.add(jsonMetaData);
        }
    }

    private void reconcileIDocDetails(final I0882Message.MdInterface mdInterface , Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {
        System.out.println("in reconcile idoc details");
        Map<String, String> idocNumberPerSiteInSapMap = new HashMap<>();
        Map<String, String> idocNumberPerNodeIdInMongoMap = new HashMap<>();
        Map<String, Map<String, String>> idocNumberPerUomPerSiteInMongoMap = new HashMap();
        List<String> idocsPresentInSapNotInMongo = new ArrayList<>();
        List<String> idocsListFromMongo = new ArrayList<>();
        List<FilteredEventsQueryResultSet> idocsListForNoPriceFound = new ArrayList<>();
        List<FilteredEventsQueryResultSet> idocsListForNoActiveUom = new ArrayList<>();

        List<String> idocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        idocsListFromSap.sort(null);
        List<PriceQueryResultSet> priceQueryResultSetListRecon = new ArrayList<>();
        List<FilteredPriceEvent> filteredeventsQueryResultSetList = new ArrayList<>();
        System.out.println("hello..");

        if ( interfaceFilters.contains(mdInterface.getInterfaceName())) {
            priceQueryResultSetListRecon = priceReconRepository.getPriceReconDataUpdatedBetweenDatesQuery(startTime, endTime, idocsListFromSap);
            System.out.println("hello");
            filteredeventsQueryResultSetList = filteredPriceEventsRepository.getFilteredPriceEventsQuery(idocsListFromSap);
        }
        if ( ! priceQueryResultSetListRecon.isEmpty()) {
            idocsListFromMongo  = priceQueryResultSetListRecon.stream().map(item -> item.getIdocNumber()).filter(value -> value != null).distinct().collect(Collectors.toList());
            if ( idocsListFromMongo.size() != 0 ) {
                idocsListFromMongo.sort(null);
            }


        }

        if ( ! filteredeventsQueryResultSetList.isEmpty()) {
//            List<EventsReconData> noPriceFoundList = new ArrayList<>();
//            List<EventsReconData> noActiveUomList = new ArrayList<>();
            for(FilteredPriceEvent filteredPriceEvent : filteredeventsQueryResultSetList) {
                for(Assortment assortment : filteredPriceEvent.getAssortmentList()) {
                    if(assortment.getFilteredReason().equals(PRODUCT_MISSING_PRICE_INFO)) {
                        FilteredEventsQueryResultSet filteredEventsQueryResultSet = new FilteredEventsQueryResultSet();
                        filteredEventsQueryResultSet.setProductId(assortment.getArticleNo());
                        filteredEventsQueryResultSet.setNodeId(assortment.getSiteNo());
                        //filteredEventsQueryResultSet.setLastUpdated(filteredPriceEvent.getLastUpdatedSource());
                        idocsListForNoPriceFound.add(filteredEventsQueryResultSet);
                    }
                    if(assortment.getFilteredReason().equals(NO_ACTIVE_UOM)) {
                        FilteredEventsQueryResultSet filteredEventsQueryResultSet = new FilteredEventsQueryResultSet();
                        filteredEventsQueryResultSet.setProductId(assortment.getArticleNo());
                        filteredEventsQueryResultSet.setNodeId(assortment.getSiteNo());
                        //filteredEventsQueryResultSet.setLastUpdated(filteredPriceEvent.getLastUpdatedSource());
                        idocsListForNoActiveUom.add(filteredEventsQueryResultSet);
                    }
//                    if(reason.equals(NO_ACTIVE_UOM)) {
//                        FilteredEventsQueryResultSet filteredEventsQueryResultSet = new FilteredEventsQueryResultSet();
//                        filteredEventsQueryResultSet.setProductId(priceQueryResultSet.getProductId().get(0));
//                        filteredEventsQueryResultSet.setNodeId(priceQueryResultSet.getNodeId().get(0));
//                        filteredEventsQueryResultSet.setLastUpdated(priceQueryResultSet.getLastUpdated());
//                        idocsListForNoActiveUom.add(filteredEventsQueryResultSet);
//                    }
                }
            }
         //   idocsListForNoPriceFound = filteredeventsQueryResultSetList.stream().filter(priceQueryResultSet -> priceQueryResultSet.getAssortmentList().contains(PRODUCT_MISSING_PRICE_INFO)).collect(Collectors.toList());
//            idocsListForNoActiveUom= filteredeventsQueryResultSetList.stream().filter(priceQueryResultSet -> priceQueryResultSet.getFilteredReason().contains(NO_ACTIVE_UOM)).collect(Collectors.toList());
//            System.out.println("idocsListForNoPriceFound size"+idocsListForNoPriceFound.size());
                        System.out.println("idocsListForNoActiveUom size"+idocsListForNoActiveUom.size());
//            List<EventsReconData> eventsSkippedDueToInactiveUom = new ArrayList<>();
//            idocsListForNoActiveUom.stream().forEach(priceQueryResultSet -> createEventsSkippedDueToUom(priceQueryResultSet, dataIntegrityResult) );


        }
        List<String> missingIdocsInMongo = new ArrayList<>(idocsListFromSap);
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
        dataIntegrityResult.setMissingIdocsInEs(missingIdocsInMongo);
        dataIntegrityResult.setAdditionalIDocsInMongo(Arrays.asList("0"));
        dataIntegrityResult.setiDocNumberPerSiteInSap(sortByValue(idocNumberPerSiteInSapMap));
        priceQueryResultSetListRecon.stream().forEach(result -> putDataIniDocNumberPerSiteNumInMongoMap(result, idocNumberPerNodeIdInMongoMap , idocNumberPerUomPerSiteInMongoMap));
        dataIntegrityResult.setiDocNumberPerNodeIdInMongo(sortByValue(idocNumberPerNodeIdInMongoMap));
        System.out.println("hello...");

        dataIntegrityResult.setEventsSkippedDueToNoActiveUom(idocsListForNoActiveUom);
        dataIntegrityResult.setEventsSkippedDueToNoPriceInfo(idocsListForNoPriceFound);
        System.out.println("hello4");

    }

//    private void createEventsSkippedDueToUom(PriceQueryResultSet priceQueryResultSet, DataIntegrityResult dataIntegrityResult) {
//        List<EventsReconData> eventsReconDataList = new ArrayList<>();
//        EventsReconData eventsReconData = new EventsReconData();
//        eventsReconData.setArticleNo(priceQueryResultSet.getProductId());
//        eventsReconData.setNodeId();
//        eventsReconData.setArticleNo();
//        dataIntegrityResult.setEventsSkippedDueToNoActiveUom();
//    }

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


    private void putDataIniDocNumberPerSiteNumInMongoMap(PriceQueryResultSet result, Map<String, String> iDocNumberPerSiteInMongoMap, Map<String, Map<String, String>> iDocNumberPerUomPerSiteInMongoMap) {
        if ( null != result.getIdocNumber() && ! (iDocNumberPerSiteInMongoMap.containsKey(result.getIdocNumber()))) {
            iDocNumberPerSiteInMongoMap.put(result.getIdocNumber(), result.getNodeId().get(0));
        }
    }

}
