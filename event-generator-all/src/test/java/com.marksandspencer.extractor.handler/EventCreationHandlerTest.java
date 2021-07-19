package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import factory.PriceFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@DirtiesContext
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {"kafka.nodeId=1000", "kafka.level = ORGANISATION"})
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

    private final ProcessorUtils processorUtils = mock(ProcessorUtils.class);


    @Value("${kafka.nodeId}")
    private String nodeId;


    @Test
    public void testIfPriceEventIsBuiltFromRawEvent() throws Exception {
        logger.info("here.." + nodeId);
        logger.info("rawpriceevent " + RAW_PRICE_EVENT);
        logger.info("pricefactory" + PriceFactory.class);
        RAW_PRICE_EVENT = PriceFactory.buildRawPriceEvent();
        logger.info("rawpriceevent " + RAW_PRICE_EVENT);
        eventCreationHandler.process(RAW_PRICE_EVENT);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }
//
//    @Test
//    public void testIfEventAttributesAreValid() throws Exception {
//        logger.info("rawpriceevent " + RAW_PRICE_EVENT);
//        logger.info("rawpriceevent " + RAW_PRICE_EVENT.toString());
//        final PriceEvent priceEvent = eventCreationHandler.buildEvent(RAW_PRICE_EVENT);
//        assertEquals(ID, priceEvent.getId());
//        assertNotNull(priceEvent.getData());
//        assertEquals(DEFAULT_PRODUCT_ID, priceEvent.getData().getPrice().getProductId());
//        assertEquals(IDOC_NO, priceEvent.getIdoc());
//    }


}
