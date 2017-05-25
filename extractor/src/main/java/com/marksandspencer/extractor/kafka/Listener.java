package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.PriceMessageHandler;
import com.marksandspencer.extractor.parser.I0020Parser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;


import java.util.concurrent.CountDownLatch;

public class Listener {

    @Autowired
    private PriceMessageHandler priceMessageHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void consume(final ConsumerRecord<?, ?> record) {
        priceMessageHandler.processMessage((String) record.value());
        latch.countDown();
    }

}
