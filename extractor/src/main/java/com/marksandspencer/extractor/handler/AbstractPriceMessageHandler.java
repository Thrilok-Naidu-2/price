package com.marksandspencer.extractor.handler;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractPriceMessageHandler {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    public abstract void handleMessage(final ConsumerRecord<?, ?> record);

}
