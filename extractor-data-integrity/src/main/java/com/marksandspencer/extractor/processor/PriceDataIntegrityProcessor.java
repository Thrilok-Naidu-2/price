package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.price.Assortment;
import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.domain.persistence.price.JsonMetaData;
import com.marksandspencer.extractor.domain.projection.FilteredEventsQueryResultSet;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.extractor.kafka.ksql.RetailPriceFullDocEventPullQuery;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import com.marksandspencer.extractor.repository.PriceReconRepository;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import com.marksandspencer.utils.datetime.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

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

    @Autowired
    RetailPriceFullDocEventPullQuery retailPriceFullDocEventPullQuery;

    @Value("#{'${interfaceFilters}'.split(',')}")
    private List<String> interfaceFilters;

    @Value("${price.dataintegrity.shouldEnableEventStreamRecon:false}")
    private boolean shouldEnableEventStreamRecon;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public PriceDataIntegrityProcessor(PriceReconRepository priceReconRepository, FilteredPriceEventsRepository filteredPriceEventsRepository) {
        this.priceReconRepository = priceReconRepository;
        this.filteredPriceEventsRepository = filteredPriceEventsRepository;
    }

    @Override
    public DataIntegrityResult getDataIntegrityResult(I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        final I0882Message.MdArticleStats articleStatus = mdInterface.getMdArticleStatus();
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

    private void reconcileJsonIDocDetails(final I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {
        List<JsonMetaData> idocsListFromMongo = new ArrayList<>();
        List<JsonMetaData> idocsListFromSap = new ArrayList<>();
        mdInterface.getMdInterfaceItems().stream().forEach(item -> putDataInidocsListFromSap(item, idocsListFromSap));
        List<PriceQueryResultSet> priceQueryResultSetListRecon = new ArrayList<>();
        if (interfaceFilters.contains(mdInterface.getInterfaceName())) {
            priceQueryResultSetListRecon = priceReconRepository.getPriceReconDataUpdatedBetweenDatesQuery(startTime, endTime, idocsListFromSap.stream().map(item -> item.getIdocNumber()).collect(Collectors.toList()));
        }
        if (!priceQueryResultSetListRecon.isEmpty()) {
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
        if (mdInterfaceItem != null) {
            JsonMetaData jsonMetaData = new JsonMetaData();
            jsonMetaData.setIdocNumber(mdInterfaceItem.getiDocNum());
            jsonMetaData.setArticleNumber(mdInterfaceItem.getArticleNumber());
            idocsListFromSap.add(jsonMetaData);
        }
    }

    private void putDataInidocsListFromMongo(PriceQueryResultSet priceQueryResultSet, List<JsonMetaData> idocsListFromMongo) {
        if (priceQueryResultSet != null) {
            JsonMetaData jsonMetaData = new JsonMetaData();
            jsonMetaData.setIdocNumber(priceQueryResultSet.getIdocNumber());
            idocsListFromMongo.add(jsonMetaData);
        }
    }

    private void reconcileIDocDetails(final I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {
        Map<String, String> idocNumberPerSiteInSapMap = new HashMap<>();
        Map<String, String> idocNumberPerNodeIdInMongoMap = new HashMap<>();
        Map<String, Map<String, String>> idocNumberPerUomPerSiteInMongoMap = new HashMap();
        List<String> idocsPresentInSapNotInMongo = new ArrayList<>();
        List<String> idocsListFromMongo = new ArrayList<>();
        List<FilteredEventsQueryResultSet> idocsListForNoPriceFound = new ArrayList<>();
        List<FilteredEventsQueryResultSet> idocsListForNoActiveUom = new ArrayList<>();
        List<FilteredEventsQueryResultSet> missingRetailPriceEvents = new ArrayList<>();

        List<String> idocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        idocsListFromSap.sort(null);
        List<PriceQueryResultSet> priceQueryResultSetListRecon = new ArrayList<>();
        List<FilteredPriceEvent> filteredeventsQueryResultSetList = new ArrayList<>();

        if (interfaceFilters.contains(mdInterface.getInterfaceName())) {
            priceQueryResultSetListRecon = priceReconRepository.getPriceReconDataUpdatedBetweenDatesQuery(startTime, endTime, idocsListFromSap);
            filteredeventsQueryResultSetList = filteredPriceEventsRepository.getFilteredPriceEventsQuery(idocsListFromSap);
        }
        if (!priceQueryResultSetListRecon.isEmpty()) {
            idocsListFromMongo = priceQueryResultSetListRecon.stream().map(item -> item.getIdocNumber()).filter(value -> value != null).distinct().collect(Collectors.toList());
            if (idocsListFromMongo.size() != 0) {
                idocsListFromMongo.sort(null);
            }
        }
        List<String> filteredEventIdocs = new ArrayList<>();
        if (!filteredeventsQueryResultSetList.isEmpty()) {
            filteredEventIdocs = filteredeventsQueryResultSetList.stream().map(filteredPriceEvent -> filteredPriceEvent.getIdocNumber()).collect(Collectors.toList());
            logger.info("filteredEventIdocs size: " + filteredEventIdocs);
            filteredeventsQueryResultSetList.stream().forEach(filteredPriceEvent -> {
                for (Assortment assortment : filteredPriceEvent.getAssortmentList()) {
                    if (assortment.getFilteredReason().equals(PRODUCT_MISSING_PRICE_INFO)) {
                        idocsListForNoPriceFound.add(getFilteredEventsQueryResultSet(filteredPriceEvent, assortment));
                    }
                    if (assortment.getFilteredReason().equals(NO_ACTIVE_UOM)) {
                        idocsListForNoActiveUom.add(getFilteredEventsQueryResultSet(filteredPriceEvent, assortment));
                    }
                }
            });
        }

        if (shouldEnableEventStreamRecon) {
            List<FilteredEventsQueryResultSet> eventCandidates = new ArrayList<>();
            List<FilteredEventsQueryResultSet> priceEventReconDataResultSet = priceReconRepository.getPriceEventReconDataUpdatedBetweenDatesQuery(startTime, endTime, idocsListFromSap);
            if (!CollectionUtils.isEmpty(priceEventReconDataResultSet)) {
                logger.info("shouldEnableEventStreamRecon- priceEventReconDataResultSet size: " + priceEventReconDataResultSet.size());
                List<String> finalFilteredEventIdocs = filteredEventIdocs;
                logger.debug("filteredEventIdocs size:" + filteredEventIdocs.size());
                logger.debug("finalFilteredEventIdocs size:" + finalFilteredEventIdocs.size());
                eventCandidates = priceEventReconDataResultSet.stream().filter(priceEventReconData -> !finalFilteredEventIdocs.contains(priceEventReconData.getIdocNumber())).collect(Collectors.toList());
            }
            if (!eventCandidates.isEmpty()) {
                logger.info("eventCandidates size: " + eventCandidates.size()); // this is at the idoc level with List of nodeIds and another list of pdt ids below the idoc
                long windowStart = startTime.toEpochMilli();
                long windowEnd = endTime.toEpochMilli();

                missingRetailPriceEvents = eventCandidates.stream()
                        .filter(eventCandidate -> !retailPriceFullDocEventPullQuery.isEventPresentInKafkaStream(eventCandidate, windowStart, windowEnd))
                        .collect(Collectors.toList());
            }
            logger.info("missingRetailPriceEvents size: " + missingRetailPriceEvents.size());
        }

        List<String> missingIdocsInMongo = new ArrayList<>(idocsListFromSap);
        System.out.println("missingIdocsInMongo" + missingIdocsInMongo.size());
        missingIdocsInMongo.removeAll(idocsListFromMongo);
        System.out.println("missingIdocsInMongo.." + missingIdocsInMongo.size());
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
        System.out.println("dataIntegrityResult.getMissingIdocsInEs()" + dataIntegrityResult.getMissingIdocsInEs());
        dataIntegrityResult.setAdditionalIDocsInMongo(Arrays.asList("0"));
        dataIntegrityResult.setiDocNumberPerSiteInSap(sortByValue(idocNumberPerSiteInSapMap));
        priceQueryResultSetListRecon.stream().forEach(result -> putDataIniDocNumberPerSiteNumInMongoMap(result, idocNumberPerNodeIdInMongoMap, idocNumberPerUomPerSiteInMongoMap));
        dataIntegrityResult.setiDocNumberPerNodeIdInMongo(sortByValue(idocNumberPerNodeIdInMongoMap));

        dataIntegrityResult.setEventsSkippedDueToNoActiveUom(idocsListForNoActiveUom);
        dataIntegrityResult.setEventsSkippedDueToNoPriceInfo(idocsListForNoPriceFound);
        dataIntegrityResult.setMissingEventsinEs(missingRetailPriceEvents);
    }

    private FilteredEventsQueryResultSet getMissingEventInfo(PriceQueryResultSet eventCandidate) {
        FilteredEventsQueryResultSet filteredEventsQueryResultSet = new FilteredEventsQueryResultSet();
        filteredEventsQueryResultSet.setProductId(eventCandidate.getProductId().get(0));
        filteredEventsQueryResultSet.setIdocNumber(eventCandidate.getIdocNumber());
        filteredEventsQueryResultSet.setNodeId(eventCandidate.getNodeId().get(0));
        filteredEventsQueryResultSet.setLastUpdated(DateUtils.parseLocalDateToInstant(eventCandidate.getLastUpdated()));
        logger.debug("getMissingEventInfo: " + filteredEventsQueryResultSet);
        return filteredEventsQueryResultSet;
    }

    private FilteredEventsQueryResultSet getFilteredEventsQueryResultSet(FilteredPriceEvent filteredPriceEvent, Assortment assortment) {
        FilteredEventsQueryResultSet filteredEventsQueryResultSet = new FilteredEventsQueryResultSet();
        filteredEventsQueryResultSet.setProductId(assortment.getArticleNo());
        filteredEventsQueryResultSet.setIdocNumber(filteredPriceEvent.getIdocNumber());
        filteredEventsQueryResultSet.setNodeId(assortment.getNodeId());
        filteredEventsQueryResultSet.setLastUpdated(filteredPriceEvent.getLastUpdatedSource());
        return filteredEventsQueryResultSet;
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
        for (String uom : iDocUomMap.values()) {
            if (iDocCountPerUom.containsKey(uom)) {
                iDocCountPerUom.put(uom, iDocCountPerUom.get(uom) + 1);
            } else {
                iDocCountPerUom.put(uom, 1);
            }
        }
        iDocCountPerUomPerSiteInMongoMap.put(k, iDocCountPerUom);
    }


    private void putDataIniDocNumberPerSiteNumInMongoMap(PriceQueryResultSet result, Map<String, String> iDocNumberPerSiteInMongoMap, Map<String, Map<String, String>> iDocNumberPerUomPerSiteInMongoMap) {
        if (null != result.getIdocNumber() && !(iDocNumberPerSiteInMongoMap.containsKey(result.getIdocNumber()))) {
            iDocNumberPerSiteInMongoMap.put(result.getIdocNumber(), result.getNodeId().get(0));
        }
    }

}
