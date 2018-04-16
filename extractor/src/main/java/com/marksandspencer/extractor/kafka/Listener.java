package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.processor.PriceMessageProcessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import java.util.concurrent.CountDownLatch;

public class Listener {

    @Autowired
    private PriceMessageProcessor priceMessageProcessor;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "#{'${kafka.topics}'.split(',')}")
    public void consumeMessage(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        priceMessageProcessor.processMessage(record);
        acknowledgment.acknowledge();
        latch.countDown();
    }

}
