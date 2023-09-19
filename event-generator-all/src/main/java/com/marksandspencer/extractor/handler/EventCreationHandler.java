package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.domain.kafka.PriceInfo;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.event.PriceHierarchy;
import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.PriceByCurrency;
import com.marksandspencer.extractor.domain.kafka.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final KafkaMessageSender kafkaMessageSender;

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/prices/v1";

    private static final String SUBJECT = "/api/prices/v1/";

    private static final String IDOC = "";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.price.all";

    private static final String MULTI_NODE = "MULTI";

    private static final String NODE_NA = "NA";
    
    private static final String SEPARATOR = "/";


    @Value("${spring.kafka.priceType}")
    private String priceType;

    @Autowired
    private ProcessorUtils processorUtils;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender, ProcessorUtils processorUtils) {
        this.kafkaMessageSender = kafkaMessageSender;
        this.processorUtils = processorUtils;
    }

    public void process(final RawPriceEvent rawPriceEvent) {


        final List<PriceEvent> priceEvents = buildEvents(rawPriceEvent);
        priceEvents.forEach(this::publishEvent);


    }

    private void publishEvent(PriceEvent priceEvent) {
        if (priceEvent != null) {
            try {
                logger.info("Sending Price Event to Kafka :" + priceEvent.toString());
                kafkaMessageSender.sendMessage(priceEvent);
            } catch (Exception e) {
                logger.error("Error occurred while sending Price Status Event." + e.getStackTrace());
                logger.error("Error occurred while sending Price Status Event e obj." + e);

            }
        } else {
            logger.info("No event generated as the node does not have any updates");
        }
    }

    public List<PriceEvent> buildEvents(RawPriceEvent rawPriceEvent) {
        List<PriceEvent> priceEventList = new ArrayList<>();
        RawPriceEvent.DocumentKey documentKey = rawPriceEvent.getDocumentKey();
        Price price ;
        //This flag is used to generate events using update description or full document events based on the need.
        if (this.applicationConfig.isMongoEventFlowEnabled() && rawPriceEvent.getOperationType().equals("update")) {
            //get lastUpdatedNodeId from updatedFields or from priceHierarchies in updateDescription
            String lastUpdatedNodeId = processorUtils.getLastUpdatedNodeIdFromUpdatedFields(rawPriceEvent.getUpdateDescription().getUpdatedFields());
            if (this.applicationConfig.isIncludeFullDocOnUpdate()) {
                price = rawPriceEvent.getFullDocument();
                logger.info("Setting lastUpdatedNodeId from updateDescription: " + lastUpdatedNodeId);
                price.setLastUpdatedNodeId(lastUpdatedNodeId);
            } else {
                //getting price from db as updateDescription wont have assortmentListType since it does not change during updates
                logger.info("Fetching price from repo for productId: " + rawPriceEvent.getDocumentKey().getId()
                        + " and nodeId: " + lastUpdatedNodeId);
                com.marksandspencer.extractor.domain.Price priceFromRepo = priceRepository.findByProductIdAndNodeId(rawPriceEvent.getDocumentKey().getId(),
                        lastUpdatedNodeId);
                logger.debug("priceFromRepo: " + priceFromRepo);
                processUpdatedHierarchy(lastUpdatedNodeId, rawPriceEvent, priceEventList, priceFromRepo);
                return priceEventList;
            }
        } else {
            price = rawPriceEvent.getFullDocument();
        }
        List<com.marksandspencer.extractor.domain.kafka.PriceHierarchy> filteredHierarchies = getFilteredHierarchies(price);
        if (filteredHierarchies.isEmpty()) {
            logger.info("None of the hierarchy's timestamp matches the article's timestamp");
        }
        filteredHierarchies.forEach(priceHierarchy -> processHierarchies(rawPriceEvent, priceEventList, documentKey, price, priceHierarchy));
        return priceEventList;
    }

    private void processUpdatedHierarchy(final String lastUpdatedNodeId, RawPriceEvent rawPriceEvent, List<PriceEvent> priceEventList, com.marksandspencer.extractor.domain.Price priceFromRepo) {

        boolean isPriceListNotToExclude = processorUtils.isPriceListNotToExclude(lastUpdatedNodeId);
        logger.info("processUpdatedHierarchy isPriceListNotToExclude" + isPriceListNotToExclude);
        if (isPriceListNotToExclude) {
            PriceEvent priceEvent = getNewPriceEvent(rawPriceEvent);

            RawPriceEvent.IdData idData = rawPriceEvent.getId();
            com.marksandspencer.extractor.domain.event.Price fullPrice = mapPriceFromRepo(priceFromRepo,  lastUpdatedNodeId);

            if (fullPrice != null) {
                String nodeId = fullPrice.getPriceHierarchy().getNodeId();
                String level = fullPrice.getPriceHierarchy().getLevel().value();
                String id = idData.getData() + "-" + nodeId;
                priceEvent.setId(id);
                if (rawPriceEvent.getDocumentKey() != null) {
                    String articleId = rawPriceEvent.getDocumentKey().getId();
                    priceEvent.setSubject(SUBJECT + priceType + SEPARATOR + articleId + SEPARATOR + level + SEPARATOR + nodeId);
                }
                String idocNum = fullPrice.getIdoc();
                logger.info("Generating event for node " + nodeId + ", idoc : " + idocNum);
                priceEvent.setIdoc(idocNum);
                priceEvent.setData(fullPrice);
                priceEventList.add(priceEvent);
            }

        } else {
            logger.warn(" The message contains an excluded price list :" + lastUpdatedNodeId);
        }
    }

    private com.marksandspencer.extractor.domain.event.Price mapPriceFromRepo(com.marksandspencer.extractor.domain.Price priceFromRepo, String lastUpdatedNodeId) {
        Optional<com.marksandspencer.extractor.domain.PriceHierarchy> updatedHierarchy = priceFromRepo.getPriceHierarchies().stream().filter(priceHierarchy1 -> priceHierarchy1.getNodeId().equals(lastUpdatedNodeId)).findFirst();
        com.marksandspencer.extractor.domain.event.Price fullPrice = new com.marksandspencer.extractor.domain.event.Price();
        fullPrice.setProductId(priceFromRepo.getProductId());
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        updatedHierarchy.ifPresent(lastUpdatedHierarchy ->
        {
            String triggeredIdoc = "";
            priceHierarchy.setLevel(lastUpdatedHierarchy.getLevel());
            priceHierarchy.setNodeId(lastUpdatedHierarchy.getNodeId());
            priceHierarchy.setSapSiteCode(lastUpdatedHierarchy.getSapSiteCode());
            final List<com.marksandspencer.extractor.domain.PriceByUnitOfPrice> updatedUnitOfPriceList = lastUpdatedHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(updatedUnitOfPriceList)) {
                com.marksandspencer.extractor.domain.PriceByUnitOfPrice updatedUnitOfPrice = updatedUnitOfPriceList.get(0);
                List<com.marksandspencer.extractor.domain.PriceByCurrency> priceByCurrencyList = updatedUnitOfPrice.getPriceByCurrency();
                List<com.marksandspencer.extractor.domain.event.PriceByCurrency> priceByCurrencies = new ArrayList<>();
                for (com.marksandspencer.extractor.domain.PriceByCurrency priceByCurrency : priceByCurrencyList) {
                    com.marksandspencer.extractor.domain.event.PriceByCurrency updatedPriceByCurrency = new com.marksandspencer.extractor.domain.event.PriceByCurrency();
                    updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
                    List<com.marksandspencer.extractor.domain.PriceInfo> updatedPriceInfos = priceByCurrency.getPriceInfoList();
                    List<com.marksandspencer.extractor.domain.PriceInfo> deactivatedTprList = priceByCurrency.getDeactivatedTprList();
                    if (!CollectionUtils.isEmpty(updatedPriceInfos)) {
                        int size = updatedPriceInfos.size();
                        com.marksandspencer.extractor.domain.PriceInfo lastPriceInfo = updatedPriceInfos.get(size - 1);
                        if (lastPriceInfo.getReconciliationData().getLastUpdated().equals(lastUpdatedHierarchy.getLastUpdated())) {
                            triggeredIdoc = lastPriceInfo.getReconciliationData().getIdocNumber();
                        }
                        List<com.marksandspencer.extractor.domain.event.PriceInfo> priceInfos = new ArrayList<>();
                        for (com.marksandspencer.extractor.domain.PriceInfo priceInfo : updatedPriceInfos) {
                            /* This case has been added to set the  IDOC value for cases where last index of merged priceListInfo's lastUpdated doesn't
                               match with reconciliation lastUpdated value */
                            if (priceInfo.getReconciliationData().getLastUpdated().equals(lastUpdatedHierarchy.getLastUpdated())) {
                                triggeredIdoc = priceInfo.getReconciliationData().getIdocNumber();
                            }
                            com.marksandspencer.extractor.domain.event.PriceInfo updatedPriceInfo = new com.marksandspencer.extractor.domain.event.PriceInfo();
                            updatedPriceInfo.setUnitOfPrice(updatedUnitOfPrice.getUnitOfPrice());
                            updatedPriceInfo.setValidFrom(priceInfo.getValidFrom());
                            updatedPriceInfo.setValidTo(priceInfo.getValidTo());
                            updatedPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
                            String conditionType = priceInfo.getConditionType().value();
                            updatedPriceInfo.setConditionType(PriceEnums.ConditionTypeTarget.valueOf(conditionType));
                            updatedPriceInfo.setAmount(priceInfo.getAmount());
                            updatedPriceInfo.setAverageAmount(priceInfo.getAverageAmount());
                            updatedPriceInfo.setUnitQty(priceInfo.getUnitQty());
                            updatedPriceInfo.setFoodsLastRetailPrice(priceInfo.getFoodsLastRetailPrice());
                            updatedPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
                            updatedPriceInfo.setPromotion(priceInfo.getPromotion());
                            updatedPriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
                            updatedPriceInfo.setTprType(priceInfo.getTprType());
                            updatedPriceInfo.setTprDescription(priceInfo.getTprDescription());
                            priceInfos.add(updatedPriceInfo);
                        }
                        updatedPriceByCurrency.setPriceInfoList(priceInfos);
                    }
                    //This condition covers a scenario  when price  update happens only to the deactivated TPR and not to the price list info
                    if (IDOC.equals(triggeredIdoc) && !CollectionUtils.isEmpty(deactivatedTprList)) {
                        com.marksandspencer.extractor.domain.PriceInfo lastDeactivatedTpr = deactivatedTprList.get(deactivatedTprList.size() - 1);
                        triggeredIdoc = lastDeactivatedTpr.getReconciliationData().getIdocNumber();
                    }

                    List<com.marksandspencer.extractor.domain.event.PriceInfo> deactivatedTprs = new ArrayList<>();
                    if (deactivatedTprList != null) {
                        for (com.marksandspencer.extractor.domain.PriceInfo priceInfo : priceByCurrency.getDeactivatedTprList()) {
                            com.marksandspencer.extractor.domain.event.PriceInfo updatedPriceInfo = new com.marksandspencer.extractor.domain.event.PriceInfo();
                            updatedPriceInfo.setUnitOfPrice(updatedUnitOfPrice.getUnitOfPrice());
                            updatedPriceInfo.setValidFrom(priceInfo.getValidFrom());
                            updatedPriceInfo.setValidTo(priceInfo.getValidTo());
                            updatedPriceInfo.setAmount(priceInfo.getAmount());
                            updatedPriceInfo.setUnitQty(priceInfo.getUnitQty());
                            updatedPriceInfo.setPromotion(priceInfo.getPromotion());
                            updatedPriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
                            updatedPriceInfo.setTprType(priceInfo.getTprType());
                            updatedPriceInfo.setTprDescription(priceInfo.getTprDescription());

                            deactivatedTprs.add(updatedPriceInfo);

                        }
                        updatedPriceByCurrency.setDeactivatedTprList(deactivatedTprs);
                    }
                    priceByCurrencies.add(updatedPriceByCurrency);
                }
                priceHierarchy.setPriceByCurrency(priceByCurrencies);
                fullPrice.setAssortmentListType(priceFromRepo.getAssortmentListType());
                fullPrice.setPriceHierarchy(priceHierarchy);
                fullPrice.setIdoc(triggeredIdoc);
            } else {
                logger.info("No active uom");
            }
        });
        if (fullPrice.getPriceHierarchy() != null) {
            return fullPrice;
        } else {
            return null;
        }
    }

    private PriceEvent getNewPriceEvent(RawPriceEvent rawPriceEvent) {
        PriceEvent priceEvent = new PriceEvent();
        priceEvent.setDatacontenttype(CONTENT_TYPE);
        priceEvent.setSource(SOURCE);
        priceEvent.setSpecversion(SPEC_VERSION);

        priceEvent.setType(TYPE);
        RawPriceEvent.ClusterTime clusterTime = rawPriceEvent.getClusterTime();
        Instant time = Instant.ofEpochMilli(clusterTime.getClusterTimeStamp().getT() * 1000);
        priceEvent.setTime(time);
        return priceEvent;
    }


    private void processHierarchies(RawPriceEvent rawPriceEvent, List<PriceEvent> priceEventList, RawPriceEvent.DocumentKey documentKey, Price price, com.marksandspencer.extractor.domain.kafka.PriceHierarchy priceHierarchy) {
        boolean isPriceListNotToExclude = processorUtils.isPriceListNotToExclude(priceHierarchy.getNodeId());
        logger.info("isPriceListNotToExclude" + isPriceListNotToExclude);
        if (isPriceListNotToExclude) {
            PriceEvent priceEvent = getNewPriceEvent(rawPriceEvent);
            RawPriceEvent.IdData idData = rawPriceEvent.getId();
            com.marksandspencer.extractor.domain.event.Price fullPrice = mapPrice(price,  priceHierarchy);

            if (fullPrice != null) {
                String nodeId = fullPrice.getPriceHierarchy().getNodeId();
                String level = fullPrice.getPriceHierarchy().getLevel().value();
                String id = idData.getData() + "-" + nodeId;
                priceEvent.setId(id);
                if (documentKey != null) {
                    String articleId = documentKey.getId();
                    priceEvent.setSubject(SUBJECT + priceType + SEPARATOR + articleId + SEPARATOR + level + SEPARATOR + nodeId);
                }
                String idocNum = fullPrice.getIdoc();
                logger.info("Generating event for node " + nodeId + ", idoc : " + idocNum);
                priceEvent.setIdoc(idocNum);
                priceEvent.setData(fullPrice);
                priceEventList.add(priceEvent);
            }

        } else {
            logger.warn(" The message contains an excluded price list :" + priceHierarchy.getNodeId());
        }
    }

    private com.marksandspencer.extractor.domain.event.Price mapPrice(final Price price, com.marksandspencer.extractor.domain.kafka.PriceHierarchy filteredHierarchy) {
        com.marksandspencer.extractor.domain.event.Price fullPrice = new com.marksandspencer.extractor.domain.event.Price();
        fullPrice.setProductId(price.getId());
        PriceHierarchy priceHierarchy = new PriceHierarchy();

        String triggeredIdoc = "";

        priceHierarchy.setLevel(filteredHierarchy.getLevel());
        priceHierarchy.setNodeId(filteredHierarchy.getNodeId());
        priceHierarchy.setSapSiteCode(filteredHierarchy.getSapSiteCode());
        final List<PriceByUnitOfPrice> filteredUnitOfPriceList = filteredHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
        if (!filteredUnitOfPriceList.isEmpty()) {
            PriceByUnitOfPrice filteredUnitOfPrice = filteredUnitOfPriceList.get(0);


            List<PriceByCurrency> priceByCurrencyList = filteredUnitOfPrice.getPriceByCurrency();
            List<com.marksandspencer.extractor.domain.event.PriceByCurrency> priceByCurrencies = new ArrayList<>();


            for (PriceByCurrency priceByCurrency : priceByCurrencyList) {
                com.marksandspencer.extractor.domain.event.PriceByCurrency updatedPriceByCurrency = new com.marksandspencer.extractor.domain.event.PriceByCurrency();
                updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
                List<PriceInfo> rawPriceInfos = priceByCurrency.getPriceInfoList();
                List<PriceInfo> deactivatedTprList = priceByCurrency.getDeactivatedTprList();
                if (!rawPriceInfos.isEmpty()) {
                    int size = rawPriceInfos.size();
                    PriceInfo lastPriceInfo = rawPriceInfos.get(size - 1);
                    if (lastPriceInfo.getReconciliationData().getLastUpdated().equals(filteredHierarchy.getLastUpdated())) {
                        triggeredIdoc = lastPriceInfo.getReconciliationData().getIdocNumber();
                    }
                    List<com.marksandspencer.extractor.domain.event.PriceInfo> priceInfos = new ArrayList<>();
                    for (PriceInfo priceInfo : rawPriceInfos) {
                        /* This case has been added to set the  IDOC value for cases where last index of merged priceListInfo's lastUpdated doesn't
                        match with reconciliation lastUpdated value */
                        if (priceInfo.getReconciliationData().getLastUpdated().equals(filteredHierarchy.getLastUpdated())) {
                            triggeredIdoc = priceInfo.getReconciliationData().getIdocNumber();
                        }
                        com.marksandspencer.extractor.domain.event.PriceInfo updatedPriceInfo = new com.marksandspencer.extractor.domain.event.PriceInfo();
                        updatedPriceInfo.setUnitOfPrice(filteredUnitOfPrice.getUnitOfPrice());
                        updatedPriceInfo.setValidFrom(priceInfo.getValidFrom());
                        updatedPriceInfo.setValidTo(priceInfo.getValidTo());
                        updatedPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
                        String conditionType = priceInfo.getConditionType().value();
                        updatedPriceInfo.setConditionType(PriceEnums.ConditionTypeTarget.valueOf(conditionType));
                        updatedPriceInfo.setAmount(priceInfo.getAmount());
                        updatedPriceInfo.setAverageAmount(priceInfo.getAverageAmount());
                        updatedPriceInfo.setUnitQty(priceInfo.getUnitQty());
                        updatedPriceInfo.setFoodsLastRetailPrice(priceInfo.getFoodsLastRetailPrice());
                        updatedPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
                        updatedPriceInfo.setPromotion(priceInfo.getPromotion());
                        updatedPriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
                        updatedPriceInfo.setTprType(priceInfo.getTprType());
                        updatedPriceInfo.setTprDescription(priceInfo.getTprDescription());
                        priceInfos.add(updatedPriceInfo);

                    }
                    updatedPriceByCurrency.setPriceInfoList(priceInfos);
                }

                List<com.marksandspencer.extractor.domain.event.PriceInfo> deactivatedTprs = new ArrayList<>();
                //This block sets the idoc value if the update came only for Deactivated TPR's
                if (deactivatedTprList != null && !deactivatedTprList.isEmpty()) {
                    if (IDOC.equals(triggeredIdoc)) {
                        PriceInfo lastDeactivatedTpr = deactivatedTprList.get(deactivatedTprList.size() - 1);
                        triggeredIdoc = lastDeactivatedTpr.getReconciliationData().getIdocNumber();
                    }
                    for (PriceInfo priceInfo : priceByCurrency.getDeactivatedTprList()) {
                        com.marksandspencer.extractor.domain.event.PriceInfo updatedPriceInfo = new com.marksandspencer.extractor.domain.event.PriceInfo();
                        updatedPriceInfo.setUnitOfPrice(filteredUnitOfPrice.getUnitOfPrice());
                        updatedPriceInfo.setValidFrom(priceInfo.getValidFrom());
                        updatedPriceInfo.setValidTo(priceInfo.getValidTo());
                        updatedPriceInfo.setAmount(priceInfo.getAmount());
                        updatedPriceInfo.setUnitQty(priceInfo.getUnitQty());
                        updatedPriceInfo.setPromotion(priceInfo.getPromotion());
                        updatedPriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
                        updatedPriceInfo.setTprType(priceInfo.getTprType());
                        updatedPriceInfo.setTprDescription(priceInfo.getTprDescription());

                        deactivatedTprs.add(updatedPriceInfo);

                    }
                    updatedPriceByCurrency.setDeactivatedTprList(deactivatedTprs);
                }
                priceByCurrencies.add(updatedPriceByCurrency);
            }
            priceHierarchy.setPriceByCurrency(priceByCurrencies);
            fullPrice.setAssortmentListType(price.getAssortmentListType());
            fullPrice.setPriceHierarchy(priceHierarchy);
            fullPrice.setIdoc(triggeredIdoc);
            return fullPrice;
        } else {
            logger.info("No active uom");
            return null;
        }
    }

    private List<com.marksandspencer.extractor.domain.kafka.PriceHierarchy> getFilteredHierarchies(Price price) {
        //Identify the hierarchy that generated the event
        List<com.marksandspencer.extractor.domain.kafka.PriceHierarchy> filteredHierarchies;
        if (price.getLastUpdatedNodeId().equals(MULTI_NODE)) {
            filteredHierarchies = price.getPriceHierarchies().stream().filter(priceHierarchy1 -> priceHierarchy1.getLastUpdated().equals(price.getCreatedTimeStamp())).collect(Collectors.toList());
        } else if (price.getLastUpdatedNodeId().equals(NODE_NA)) {
            filteredHierarchies = new ArrayList<>();
        } else {
            filteredHierarchies = price.getPriceHierarchies().stream().filter(priceHierarchy1 -> priceHierarchy1.getNodeId().equals(price.getLastUpdatedNodeId())).collect(Collectors.toList());
        }
        return filteredHierarchies;
    }


}

