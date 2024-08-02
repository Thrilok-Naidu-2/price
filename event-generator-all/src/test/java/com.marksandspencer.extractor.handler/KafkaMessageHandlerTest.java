package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class KafkaMessageHandlerTest {

    private final KafkaMessageParser kafkaMessageParser = mock(KafkaMessageParser.class);

    private static final RawPriceEvent RAW_PRICE_EVENT = PriceFactory.buildRawPriceEvent(PriceEnums.ConditionType.RETAIL, PriceEnums.ConditionTypeSap.VKP0, true, false);

    private final EventCreationHandler eventCreationHandler = mock(EventCreationHandler.class);

    private final KafkaMessageHandler kafkaMessageHandler = new KafkaMessageHandler(kafkaMessageParser, eventCreationHandler);


    @Test
    public void testIfEventHandlerIsInvoked() throws Exception {

        when(kafkaMessageParser.unmarshalPriceMessage(any())).thenReturn(RAW_PRICE_EVENT);
        ConsumerRecord<String, String> record = new ConsumerRecord<>("topic", 0, 123L, "key", "value");
        kafkaMessageHandler.process(record);

        verify(eventCreationHandler, times(1)).process(RAW_PRICE_EVENT);
    }
}
