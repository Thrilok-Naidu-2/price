package com.marksandspencer.extractor.handler;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class GenericPriceMessageHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PriceMessageHandlerFactory priceMessageHandlerFactory;

    public void processMessage(final ConsumerRecord<?, ?> record) {
        final PriceMessageHandler priceMessageHandler = priceMessageHandlerFactory.getPriceMessageHandler(record.topic());
        priceMessageHandler.processMessage(record);
    }

}
