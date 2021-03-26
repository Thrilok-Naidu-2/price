package com.marksandspencer.extractor.handler;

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
    private static final String SUBJECT = "/api/prices/v1/retailPrice/";


    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.price.all";

    @Autowired
    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final RawPriceEvent rawPriceEvent, String nodeId, String level) {


        final PriceEvent priceEvent = buildEvent(rawPriceEvent, nodeId, level);
        try {
            logger.info("Sending Price Event to Kafka :" + priceEvent.toString());
            kafkaMessageSender.sendMessage(priceEvent);
        } catch (Exception e) {
            logger.error("Error occurred while sending Price Status Event.");
        }

    }

    public PriceEvent buildEvent(RawPriceEvent rawPriceEvent, String nodeId, String level) {
        PriceEvent priceEvent = new PriceEvent();
        RawPriceEvent.DocumentKey documentKey = rawPriceEvent.getDocumentKey();

        if (documentKey != null) {
            String articleId = documentKey.getId();
            priceEvent.setSubject(SUBJECT + articleId + "/" + level + "/" + nodeId);
        }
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
        com.marksandspencer.extractor.domain.event.Price fullPrice = mapPrice(rawPriceEvent, priceEvent, nodeId);

        PriceEvent.Data data = new PriceEvent.Data();
        data.setPrice(fullPrice);
        priceEvent.setData(data);

        return priceEvent;
    }

    private com.marksandspencer.extractor.domain.event.Price mapPrice(final RawPriceEvent rawPriceEvent, final PriceEvent priceEvent, final String nodeId) {
        Price price = rawPriceEvent.getFullDocument();
        com.marksandspencer.extractor.domain.event.Price fullPrice = new com.marksandspencer.extractor.domain.event.Price();
        fullPrice.setProductId(price.getId());
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        com.marksandspencer.extractor.domain.kafka.PriceHierarchy filteredHierarchy = new com.marksandspencer.extractor.domain.kafka.PriceHierarchy();

        List<com.marksandspencer.extractor.domain.kafka.PriceHierarchy> filteredHierarchies = price.getPriceHierarchies().stream().filter(priceHierarchy1 -> priceHierarchy1.getNodeId().equals(nodeId)).collect(Collectors.toList());
        if (!filteredHierarchies.isEmpty()) {
            filteredHierarchy = filteredHierarchies.get(0);
        }
        priceHierarchy.setLevel(filteredHierarchy.getLevel());
        priceHierarchy.setNodeId(filteredHierarchy.getNodeId());
        priceHierarchy.setSapSiteCode(filteredHierarchy.getSapSiteCode());
        final List<PriceByUnitOfPrice> filteredUnitOfPriceList = filteredHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
        PriceByUnitOfPrice filteredUnitOfPrice = new PriceByUnitOfPrice();
        if (!filteredUnitOfPriceList.isEmpty()) {
            filteredUnitOfPrice = filteredUnitOfPriceList.get(0);
        }
        List<PriceByCurrency> priceByCurrencyList = filteredUnitOfPrice.getPriceByCurrency();
        List<com.marksandspencer.extractor.domain.event.PriceByCurrency> priceByCurrencies = new ArrayList<>();


        for (PriceByCurrency priceByCurrency : priceByCurrencyList) {
            com.marksandspencer.extractor.domain.event.PriceByCurrency priceByCurrency1 = new com.marksandspencer.extractor.domain.event.PriceByCurrency();
            priceByCurrency1.setCurrency(priceByCurrency.getCurrency());
            priceByCurrency1.setPriceInfoList(priceByCurrency.getPriceInfoList());
            priceByCurrencies.add(priceByCurrency1);
        }

        priceHierarchy.setPriceByCurrency(priceByCurrencies);
        fullPrice.setPriceHierarchy(priceHierarchy);
        return fullPrice;
    }


}
