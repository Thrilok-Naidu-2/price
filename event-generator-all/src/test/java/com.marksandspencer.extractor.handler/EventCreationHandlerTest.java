package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import factory.ProductFactory;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EventCreationHandlerTest {

    private static final RawPriceEvent RAW_PRODUCT_EVENT = ProductFactory.buildRawProductEvent();

    private static final PriceEvent PRODUCT_EVENT = ProductFactory.buildProductEvent();

    private static final String DEFAULT_PRODUCT_ID = "000000000060194916";

    public static final String IDOC_NO = "0000001973424154";

    private static final String ID = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);


    private final EventCreationHandler eventCreationHandler = new EventCreationHandler(kafkaMessageSender);

    @Test
    public void testIfProductEventIsBuiltFromRawEvent() throws Exception {
        eventCreationHandler.process(RAW_PRODUCT_EVENT);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testIfEventAttributesAreValid() throws Exception {

        final PriceEvent priceEvent = eventCreationHandler.buildEvent(RAW_PRODUCT_EVENT);
        assertEquals(ID, priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(DEFAULT_PRODUCT_ID, priceEvent.getData().getPrice().getProductId());
        assertEquals(IDOC_NO, priceEvent.getIdoc());
    }


}
