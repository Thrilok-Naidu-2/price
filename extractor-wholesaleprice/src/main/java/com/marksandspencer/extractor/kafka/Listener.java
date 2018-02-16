package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.WholesalePriceMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.concurrent.CountDownLatch;

public class Listener {

    @Autowired
    private WholesalePriceMessageHandler wholesalePriceMessageHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.i0036.topic}")
    public void consumeI0036Message(final ConsumerRecord<?, ?> record) {
        wholesalePriceMessageHandler.processMessage(record);
        latch.countDown();
    }

}
