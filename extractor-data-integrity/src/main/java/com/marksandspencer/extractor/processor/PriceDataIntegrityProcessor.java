package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.price.Assortment;
import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.domain.persistence.price.JsonMetaData;
import com.marksandspencer.extractor.domain.persistence.price.PriceEnums;
import com.marksandspencer.extractor.domain.projection.FilteredEventsQueryResultSet;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.extractor.kafka.ksql.PriceFullDocEventPullQuery;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import com.marksandspencer.extractor.repository.PriceReconRepository;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import com.marksandspencer.utils.datetime.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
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
    PriceFullDocEventPullQuery priceFullDocEventPullQuery;

    @Value("#{'${interfaceFilters}'.split(',')}")
    private List<String> interfaceFilters;

    @Value("#{'${interfaceFiltersForEvents}'.split(',')}")
    private List<String> interfaceFiltersForEvents;

    @Value("${price.dataintegrity.shouldEnableEventStreamRecon:true}")
    private boolean shouldEnableEventStreamRecon;

    @Value("${isEventsEnabledForCandh}")
    private boolean isEventsEnabledForCandh;

    public static final String PRICE_IDOC = "priceIdoc";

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
        List<FilteredEventsQueryResultSet> missingRetailPriceEvents = new ArrayList<>();
        var wrapper = new Object()
        {
            long actualEventCount = 0;
            long countOfFoodsUpdate = 0;
            long countOfCandHUpdate = 0;
            long countOfOutletUpdate = 0;
        };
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
        Map<String, List<Assortment>> filteredEventIdocs = new HashMap<>();
        logger.info("filteredeventsQueryResultSetList size: " + filteredeventsQueryResultSetList.size());
        if (!filteredeventsQueryResultSetList.isEmpty()) {
            filteredEventIdocs = filteredeventsQueryResultSetList.stream().collect(Collectors.toMap(FilteredPriceEvent::getIdocNumber, FilteredPriceEvent::getAssortmentList));
            logger.info("filteredEventIdocs size: " + filteredEventIdocs.size());
        }

        if (shouldEnableEventStreamRecon && interfaceFiltersForEvents.contains(mdInterface.getInterfaceName())) {
            if (!CollectionUtils.isEmpty(priceQueryResultSetListRecon)) {
                logger.info("shouldEnableEventStreamRecon- priceQueryResultSetListRecon size: " + priceQueryResultSetListRecon.size());
                Map<String, List<Assortment>> finalFilteredEventIdocs = filteredEventIdocs;
                logger.info("finalFilteredEventIdocs size:" + finalFilteredEventIdocs.size());
                Map<String, List<String>> streamDataMap = priceFullDocEventPullQuery.getRetailPriceFullDocEvents(mdInterface.getInterfaceName());
                priceQueryResultSetListRecon.stream().forEach(eventCandidate -> {

                    long expectedEventCount;
                    List<String> differences;
                    List<Integer> indexValueOfCandHUpdates = new ArrayList<>();
                    List<Integer> indexValueOfFoodsUpdate = new ArrayList<>();
                    List<Integer> indexValueOfOutletUpdates = new ArrayList<>();
                    List<String> productIdsOfTypeCandH = new ArrayList<>();
                    List<String> productIdsOfTypeFoods = new ArrayList<>();
                    List<String> productIdsOfTypeOutlet = new ArrayList<>();


                    /**
                     * Since we are converting the data fetched from our recon collection to PriceQueryResultSet
                     * we have to find the index of CandH updates from the assortmentListType of recon result
                     * and post that we can use the index of CandH updates to find the product Id's of assortmentListType CandH
                     * we will remove the  list of productId's from our legitimate event candidates
                     **/

                    //Have to get the count of foods,CandH and Outlet
                    eventCandidate.getAssortmentListType().stream()
                            .forEach(assortmentListType -> {
                                if (assortmentListType.equals(PriceEnums.AssortmentListType.ClothingAndHome)) {
                                    Integer indexValue = eventCandidate.getAssortmentListType().indexOf(assortmentListType);
                                    indexValueOfCandHUpdates.add(indexValue);
                                } else if (assortmentListType.equals(PriceEnums.AssortmentListType.Foods)) {
                                    Integer indexValue = eventCandidate.getAssortmentListType().indexOf(assortmentListType);
                                    indexValueOfFoodsUpdate.add(indexValue);
                                } else if (assortmentListType.equals(PriceEnums.AssortmentListType.Outlet)) {
                                    Integer indexValue = eventCandidate.getAssortmentListType().indexOf(assortmentListType);
                                    indexValueOfOutletUpdates.add(indexValue);
                                }
                            });
                    eventCandidate.getProductId().stream()
                            .forEach(productId -> {
                                if (indexValueOfCandHUpdates.contains(eventCandidate.getProductId().indexOf(productId))) {
                                    productIdsOfTypeCandH.add(productId);
                                } else if (indexValueOfFoodsUpdate.contains(eventCandidate.getProductId().indexOf(productId))) {
                                    productIdsOfTypeFoods.add(productId);
                                } else if (indexValueOfOutletUpdates.contains(eventCandidate.getProductId().indexOf(productId))) {
                                    productIdsOfTypeOutlet.add(productId);
                                }
                            });
                    MDC.put(PRICE_IDOC, eventCandidate.getIdocNumber());
                    List<String> filteredProducts = new ArrayList<>();
                    List<Assortment> filteredAssortmentList = finalFilteredEventIdocs.get(eventCandidate.getIdocNumber());
                    if (!CollectionUtils.isEmpty(filteredAssortmentList)) {
                        logger.debug("filteredAssortmentList size for the price idoc:" + filteredAssortmentList.size());
                        filteredProducts = filteredAssortmentList.stream()
                                .map(Assortment::getArticleNo).collect(Collectors.toList());
                    }
                    logger.debug("filteredProducts for the price idoc:" + filteredProducts);
                    List<String> missingEventProductIds = new ArrayList<>(eventCandidate.getProductId());
                    missingEventProductIds.removeAll(filteredProducts);

                    //Here we are removing productId's of type CandH from the legitimate event candidates
                    if (!isEventsEnabledForCandh) {
                        logger.info("Removing the CandH productId's of count {} from the legitimate event candidate list", productIdsOfTypeCandH.size());
                        missingEventProductIds.removeAll(productIdsOfTypeCandH);
                    }

                    //At this point missingEventProductIds contains legitimate event candidates[event candidate takes from recon collection - article's filtered in the extractor]
                    if (!CollectionUtils.isEmpty(missingEventProductIds)) {
                        expectedEventCount = missingEventProductIds.size();
                        if (!CollectionUtils.isEmpty(streamDataMap)) {
                            List<String> streamProductIds = streamDataMap.get(eventCandidate.getIdocNumber());
                            if (!CollectionUtils.isEmpty(streamProductIds)) {
                                missingEventProductIds.removeAll(streamProductIds);

                                //Here we are filtering out the product id's that are present in the stream to update the count of events generated for the each type
                                differences = productIdsOfTypeFoods.stream().filter(element -> ! streamProductIds.contains(element)).collect(Collectors.toList());
                                wrapper.countOfFoodsUpdate += (productIdsOfTypeFoods.size() - differences.size());
                                differences = productIdsOfTypeCandH.stream().filter(element -> ! streamProductIds.contains(element)).collect(Collectors.toList());
                                wrapper.countOfCandHUpdate += (productIdsOfTypeCandH.size() - differences.size());
                                differences = productIdsOfTypeOutlet.stream().filter(element -> ! streamProductIds.contains(element)).collect(Collectors.toList());
                                wrapper.countOfOutletUpdate += (productIdsOfTypeOutlet.size() - differences.size());
                            }
                        }
                        logger.debug("missingEventProductIds for the price idoc:" + missingEventProductIds);

                        if (!CollectionUtils.isEmpty(missingEventProductIds)) {
                            wrapper.actualEventCount += expectedEventCount - missingEventProductIds.size();
                            missingRetailPriceEvents.addAll(getMissingEventInfo(eventCandidate, missingEventProductIds));
                        } else {
                            wrapper.actualEventCount += expectedEventCount ;
                        }

                    }
                    MDC.remove(PRICE_IDOC);
                });
            }
            logger.info("missingRetailPriceEvents size: " + missingRetailPriceEvents.size());
        }

        List<String> missingIdocsInMongo = new ArrayList<>(idocsListFromSap);
        System.out.println("missingIdocsInMongo" + missingIdocsInMongo.size());
        missingIdocsInMongo.removeAll(idocsListFromMongo);
        System.out.println("missingIdocsInMongo.." + missingIdocsInMongo.size());
        dataIntegrityResult.setiDocCountInMongo(idocsListFromMongo.size());
        dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));
        if (mdInterface.getMdPriceStatusList() != null) {
            dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).collect(Collectors.toList()));
            dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).distinct().collect(Collectors.toList()));
            dataIntegrityResult.setSiteNumInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getPricingSiteNum()).distinct().collect(Collectors.toList()));
            dataIntegrityResult.setConditionTypeInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getConditionType()).distinct().collect(Collectors.toList()));
            dataIntegrityResult.setUomInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getUom()).distinct().collect(Collectors.toList()));
        } else {
            logger.warn("Z1MD_PRICE_STATS : missing in the manifest file with CorrelationId - " + MDC.get("correlationid"));
        }
        MDC.remove("correlationid");
        dataIntegrityResult.setPrcDircCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceDirectCount()));
        dataIntegrityResult.setPriceModifiedCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceModifiedCount()));
        dataIntegrityResult.setMissingIdocsInEs(missingIdocsInMongo);
        System.out.println("dataIntegrityResult.getMissingIdocsInEs()" + dataIntegrityResult.getMissingIdocsInEs());
        dataIntegrityResult.setAdditionalIDocsInMongo(Arrays.asList("0"));
        dataIntegrityResult.setiDocNumberPerSiteInSap(sortByValue(idocNumberPerSiteInSapMap));
        priceQueryResultSetListRecon.stream().forEach(result -> putDataIniDocNumberPerSiteNumInMongoMap(result, idocNumberPerNodeIdInMongoMap, idocNumberPerUomPerSiteInMongoMap));
        dataIntegrityResult.setiDocNumberPerNodeIdInMongo(sortByValue(idocNumberPerNodeIdInMongoMap));

        dataIntegrityResult.setMissingEventsinEs(missingRetailPriceEvents);
        dataIntegrityResult.setEventCountInEs(wrapper.actualEventCount);
        dataIntegrityResult.setCountOfFoodsUpdate(wrapper.countOfFoodsUpdate);
        dataIntegrityResult.setCountOfCandHUpdate(wrapper.countOfCandHUpdate);
        dataIntegrityResult.setCountOfOutletUpdate(wrapper.countOfOutletUpdate);
    }

    private List<FilteredEventsQueryResultSet> getMissingEventInfo(PriceQueryResultSet eventCandidate, List<String> missingEventProductIds) {
        List<FilteredEventsQueryResultSet> missingEvents  = missingEventProductIds.stream().map(missingEventProductId -> {
            FilteredEventsQueryResultSet missingEvent = new FilteredEventsQueryResultSet();
            missingEvent.setProductId(missingEventProductId);
            missingEvent.setIdocNumber(eventCandidate.getIdocNumber());
            missingEvent.setNodeId(eventCandidate.getNodeId().get(0));
            missingEvent.setLastUpdated(DateUtils.parseLocalDateToInstant(eventCandidate.getLastUpdated()));
            return missingEvent; }).collect(Collectors.toList());
        logger.debug("eventCandidate idoc: " + eventCandidate.getIdocNumber());
        logger.debug("getMissingEventInfo size: " + missingEvents.size());
        return missingEvents;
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
