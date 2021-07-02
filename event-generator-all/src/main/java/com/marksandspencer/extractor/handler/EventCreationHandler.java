package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.domain.kafka.PriceInfo;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.event.PriceHierarchy;
import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.PriceByCurrency;
import com.marksandspencer.extractor.domain.kafka.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final KafkaMessageSender kafkaMessageSender;

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/prices/v1";

    //"/v1/retailPrice/{productId}/{level}/{nodeId}"
    private static final String SUBJECT = "/api/prices/v1/";


    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.price.all";

    @Value("${kafka.nodeId}")
    private String nodeId;

    @Value("${kafka.priceType}")
    private String priceType;


    @Autowired
    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final RawPriceEvent rawPriceEvent) {


        final PriceEvent priceEvent = buildEvent(rawPriceEvent);
        if (priceEvent != null) {
            try {
                logger.info("Sending Price Event to Kafka :" + priceEvent.toString());
                kafkaMessageSender.sendMessage(priceEvent);
            } catch (Exception e) {
                logger.error("Error occurred while sending Price Status Event.");
            }
        } else {
            logger.info("No event generated as the node does not have any updates");
        }

    }

    public PriceEvent buildEvent(RawPriceEvent rawPriceEvent) {
        PriceEvent priceEvent = new PriceEvent();
        RawPriceEvent.DocumentKey documentKey = rawPriceEvent.getDocumentKey();


        priceEvent.setDatacontenttype(CONTENT_TYPE);
        priceEvent.setSource(SOURCE);
        priceEvent.setSpecversion(SPEC_VERSION);
        RawPriceEvent.IdData idData = rawPriceEvent.getId();
        String id = idData.getData();
        priceEvent.setId(id);
        priceEvent.setType(TYPE);
        RawPriceEvent.ClusterTime clusterTime = rawPriceEvent.getClusterTime();
        Instant time = Instant.ofEpochMilli(clusterTime.getClusterTimeStamp().getT() * 1000);
        priceEvent.setTime(time);
        com.marksandspencer.extractor.domain.event.Price fullPrice = mapPrice(rawPriceEvent, priceEvent);

        if (fullPrice != null) {
            String nodeId = fullPrice.getPriceHierarchy().getNodeId();
            String level = fullPrice.getPriceHierarchy().getLevel().value();
            if (documentKey != null) {
                String articleId = documentKey.getId();
                priceEvent.setSubject(SUBJECT + priceType + "/" + articleId + "/" + level + "/" + nodeId);
            }
            String idocNum = fullPrice.getIdoc();
            logger.info("Generating event for node " + nodeId + ", idoc : " + idocNum);
            PriceEvent.Data data = new PriceEvent.Data();
            data.setPrice(fullPrice);
            priceEvent.setIdoc(idocNum);
            priceEvent.setData(data);
            return priceEvent;
        } else {
            return null;
        }
    }

    private com.marksandspencer.extractor.domain.event.Price mapPrice(final RawPriceEvent rawPriceEvent, final PriceEvent priceEvent) {
        Price price = rawPriceEvent.getFullDocument();
        com.marksandspencer.extractor.domain.event.Price fullPrice = new com.marksandspencer.extractor.domain.event.Price();
        fullPrice.setProductId(price.getId());
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        com.marksandspencer.extractor.domain.kafka.PriceHierarchy filteredHierarchy = new com.marksandspencer.extractor.domain.kafka.PriceHierarchy();
        String triggeredIdoc = "";
//		List<com.marksandspencer.extractor.domain.kafka.PriceHierarchy> filteredHierarchies = price.getPriceHierarchies().stream().filter(priceHierarchy1 -> priceHierarchy1.getNodeId().equals(nodeId)).collect(Collectors.toList());
//		if (!filteredHierarchies.isEmpty()) {
//			filteredHierarchy = filteredHierarchies.get(0);
//		}

        //Identify the hierarchy that generated the event
        List<com.marksandspencer.extractor.domain.kafka.PriceHierarchy> filteredHierarchies = price.getPriceHierarchies().stream().filter(priceHierarchy1 -> priceHierarchy1.getLastUpdated().equals(price.getCreatedTimeStamp())).collect(Collectors.toList());
        if (!filteredHierarchies.isEmpty()) {
            filteredHierarchy = filteredHierarchies.get(0);
        }


        //Checking if the update is for the required node
        if (filteredHierarchy.getNodeId().equals(nodeId)) {
//		if (price.getCreatedTimeStamp().equals(filteredHierarchy.getLastUpdated())) {
            priceHierarchy.setLevel(filteredHierarchy.getLevel());
            priceHierarchy.setNodeId(filteredHierarchy.getNodeId());
            priceHierarchy.setSapSiteCode(filteredHierarchy.getSapSiteCode());
            final List<PriceByUnitOfPrice> filteredUnitOfPriceList = filteredHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
            PriceByUnitOfPrice filteredUnitOfPrice = new PriceByUnitOfPrice();
            if (!filteredUnitOfPriceList.isEmpty()) {
                filteredUnitOfPrice = filteredUnitOfPriceList.get(0);

            }
//			PriceEnums.UnitOfPrice unitOfPrice = filteredUnitOfPrice.getUnitOfPrice();
            List<PriceByCurrency> priceByCurrencyList = filteredUnitOfPrice.getPriceByCurrency();
            List<com.marksandspencer.extractor.domain.event.PriceByCurrency> priceByCurrencies = new ArrayList<>();


            for (PriceByCurrency priceByCurrency : priceByCurrencyList) {
                com.marksandspencer.extractor.domain.event.PriceByCurrency updatedPriceByCurrency = new com.marksandspencer.extractor.domain.event.PriceByCurrency();
                updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
//				priceInfos.forEach(priceInfo -> priceInfo.setUnitOfPrice(unitOfPrice));
                List<PriceInfo> rawPriceInfos = priceByCurrency.getPriceInfoList();
//                if (!rawPriceInfos.isEmpty()) {
//                    triggeredIdoc = rawPriceInfos.get(0).getReconciliationData().getIdocNumber();
//                    logger.info("Triggered idoc" + triggeredIdoc + "is for the hierarchy " + nodeId);
//
//                }

                List<com.marksandspencer.extractor.domain.kafka.PriceInfo> filteredRawPriceInfos = rawPriceInfos.stream().filter(priceInfo -> priceInfo.getReconciliationData().getLastUpdated().equals(price.getCreatedTimeStamp())).collect(Collectors.toList());
                if (!filteredRawPriceInfos.isEmpty()) {
                    triggeredIdoc = filteredRawPriceInfos.get(0).getReconciliationData().getIdocNumber();
                }
                List<com.marksandspencer.extractor.domain.event.PriceInfo> priceInfos = new ArrayList<>();

                for (PriceInfo priceInfo : rawPriceInfos) {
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
                priceByCurrencies.add(updatedPriceByCurrency);
            }


            priceHierarchy.setPriceByCurrency(priceByCurrencies);
            //String assortmentListType = price.getAssortmentListType().value();
            fullPrice.setAssortmentListType(fullPrice.getAssortmentListType());
            fullPrice.setPriceHierarchy(priceHierarchy);
            fullPrice.setIdoc(triggeredIdoc);
            return fullPrice;
        } else {
            logger.info("Raw event not generated for the required node");
            return null;
        }

    }


}
