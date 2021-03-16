package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final KafkaMessageSender kafkaMessageSender;

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/products/v1";

    private static final String SUBJECT = "/api/products/v1/id/";


    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.product.all";

    @Autowired
    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final RawPriceEvent rawPriceEvent) {

        Price price = rawPriceEvent.getFullDocument();

//        if (price.getAssortmentListType().equals(ProductEnums.AssortmentListType.FOODS)) {

            final PriceEvent priceEvent = buildEvent(rawPriceEvent);
            try {
                logger.info("Sending Price Event to Kafka :" + priceEvent.toString());
                kafkaMessageSender.sendMessage(priceEvent);
            } catch (Exception e) {
                logger.error("Error occurred while sending Price Status Event.");
            }
//        } else {
//            logger.info("Not generating event as it is not a foods price");
//
//        }

    }

    public PriceEvent buildEvent(RawPriceEvent rawPriceEvent) {
        PriceEvent priceEvent = new PriceEvent();
        RawPriceEvent.DocumentKey documentKey = rawPriceEvent.getDocumentKey();

        if (documentKey != null) {
            String articleId = documentKey.getId();
            priceEvent.setSubject(SUBJECT + articleId);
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
        com.marksandspencer.extractor.domain.event.Price fullPrice = mapProduct(rawPriceEvent, priceEvent);

        PriceEvent.Data data = new PriceEvent.Data();
        data.setPrice(fullPrice);
        priceEvent.setData(data);

        return priceEvent;
    }

    private com.marksandspencer.extractor.domain.event.Price mapProduct(final RawPriceEvent rawProductEvent, final PriceEvent priceEvent) {
        Price price = rawProductEvent.getFullDocument();
        priceEvent.setIdoc(price.getSourceTransactionId());
        com.marksandspencer.extractor.domain.event.Price fullPrice = new com.marksandspencer.extractor.domain.event.Price();
        fullPrice.setProductId(price.getId());
        fullPrice.setParentProductId(price.getParentProductId());
        fullPrice.setLegacyProductId(price.getLegacyProductId());
        fullPrice.setProductType(price.getProductType());
        fullPrice.setMerchandiseCat(price.getMerchandiseCat());
        fullPrice.setBarcodes(price.getBarcodes());
        fullPrice.setStatus(price.getStatus());
        fullPrice.setBrandId(price.getBrandId());
        fullPrice.setBrandDesc(price.getBrandDesc());
        fullPrice.setAssortmentListType(price.getAssortmentListType());
        fullPrice.setStrokeNumber(price.getStrokeNumber());
        fullPrice.setHierarchyLevel8(price.getHierarchyLevel8());
        fullPrice.setColourCode(price.getColourCode());
        fullPrice.setBarcodeIndicator(price.isBarcodeIndicator());
        fullPrice.setColourDesc(price.getColourDesc());
        fullPrice.setCustoms(price.getCustoms());
        fullPrice.setProductDescriptions(price.getProductDescriptions());
        fullPrice.setConsumerInformation(price.getConsumerInformation());
        fullPrice.setProductRestrictions(price.getProductRestrictions());
        fullPrice.setSize(price.getSize());
        fullPrice.setLegacySize(price.getLegacySize());
        fullPrice.setColours(price.getColours());
        fullPrice.setSeason(price.getSeason());
        fullPrice.setEcomExclusive(price.isEcomExclusive());
        fullPrice.setProductLife(price.getProductLife());
        fullPrice.setBaseTradeItemFormat(price.getBaseTradeItemFormat());
        fullPrice.setDemandPlanning(price.getDemandPlanning());
        fullPrice.setVersion(price.getVersion());
        fullPrice.setGroups(price.getGroups());
        fullPrice.setTax(price.getTax());
        fullPrice.setStrokeDesc(price.getStrokeDesc());
        fullPrice.setStoreDisplaySales(price.getStoreDisplaySales());
        LocalDate suspendedDate = Instant.ofEpochMilli(price.getSuspendedDate()).atZone(ZoneOffset.UTC).toLocalDate();
        fullPrice.setSuspendedDate(suspendedDate);
        fullPrice.setSuppliers(price.getSuppliers());
        fullPrice.setPack(price.getPack());
        fullPrice.setProperties(price.getProperties());
        fullPrice.setProperties(price.getProperties());
        fullPrice.setHierarchies(price.getHierarchies());
        fullPrice.setBoms(price.getBoms());
        fullPrice.setProductHierarchies(price.getProductHierarchies());
        return fullPrice;
    }


}
