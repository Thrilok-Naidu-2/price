package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.processor.PriceMessageProcessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PriceMessageHandler {

    @Autowired
    private PriceMessageProcessor processor;

    public void handleMessage(final ConsumerRecord<?, ?> priceRecord) {
        processor.processMessage(priceRecord);
    }

}
