package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import factory.PriceFactory;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EventCreationHandlerTest {

    private static  RawPriceEvent RAW_PRICE_EVENT =  new RawPriceEvent();

    private static final PriceEvent PRICE_EVENT = PriceFactory.buildPriceEvent();

    private static final String DEFAULT_PRODUCT_ID = "000000000060194916";

    public static final String IDOC_NO = "0000001973424154";

    private static final String ID = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);


    private final EventCreationHandler eventCreationHandler = new EventCreationHandler(kafkaMessageSender);

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String DATA = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private static final String OPERATION_TYPE = "replace";



    @Test
    public void testIfProductEventIsBuiltFromRawEvent() throws Exception {
        logger.info("here..");
        logger.info("rawpriceevent " + RAW_PRICE_EVENT);
        logger.info("pricefactory" + PriceFactory.class);
        logger.info("priceevent " + PRICE_EVENT);
        RAW_PRICE_EVENT = buildRawPriceEvent();
        logger.info("rawpriceevent " + RAW_PRICE_EVENT);
        eventCreationHandler.process(RAW_PRICE_EVENT);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    private  RawPriceEvent buildRawPriceEvent() {
        RawPriceEvent rawPriceEvent = new RawPriceEvent();
        RawPriceEvent.ClusterTime clusterTime = new RawPriceEvent.ClusterTime();
        RawPriceEvent.ClusterTimeStamp clusterTimeStamp = new RawPriceEvent.ClusterTimeStamp();
        clusterTimeStamp.setT(1612447509L);
        clusterTime.setClusterTimeStamp(clusterTimeStamp);
        rawPriceEvent.setClusterTime(clusterTime);
        RawPriceEvent.DocumentKey documentKey = new RawPriceEvent.DocumentKey();
        documentKey.setId(DEFAULT_PRODUCT_ID);
        rawPriceEvent.setDocumentKey(documentKey);

        Price fullDocument = buildFullDocument();
        rawPriceEvent.setFullDocument(fullDocument);

        RawPriceEvent.IdData idData = new RawPriceEvent.IdData();
        idData.setData(DATA);
        rawPriceEvent.setId(idData);
        rawPriceEvent.setOperationType(OPERATION_TYPE);
        return rawPriceEvent;
    }

    private static Price buildFullDocument() {
        final Price price = new Price();
        price.setId(DEFAULT_PRODUCT_ID);
        return price;
    }

    @Test
    public void testIfEventAttributesAreValid() throws Exception {
        logger.info("rawpriceevent " + RAW_PRICE_EVENT);
        logger.info("rawpriceevent " + RAW_PRICE_EVENT.toString());
        final PriceEvent priceEvent = eventCreationHandler.buildEvent(RAW_PRICE_EVENT);
        assertEquals(ID, priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(DEFAULT_PRODUCT_ID, priceEvent.getData().getPrice().getProductId());
        assertEquals(IDOC_NO, priceEvent.getIdoc());
    }


}
