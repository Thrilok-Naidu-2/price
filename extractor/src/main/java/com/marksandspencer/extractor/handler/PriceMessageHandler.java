package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.processor.PriceMessageProcessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;

public class PriceMessageHandler extends AbstractPriceMessageHandler {

    @Autowired
    private PriceMessageProcessor processor;

    public void handleMessage(final ConsumerRecord<?, ?> record) {
        processor.processMessage(record);
    }

}
