package com.marksandspencer.processor.kafka;

import com.marksandspencer.processor.handler.PriceMessageHandler;
import com.marksandspencer.processor.handler.StorePriceMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;


import java.util.concurrent.CountDownLatch;

public class Listener {

    @Autowired
    private PriceMessageHandler priceMessageHandler;

    @Autowired
    private StorePriceMessageHandler storePriceMessageHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.i0020.topic}")
    public void consumeI0020Message(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        priceMessageHandler.processMessage(record);
        acknowledgment.acknowledge();
        latch.countDown();
    }


    @KafkaListener(topics = "${kafka.i0165.topic}")
    public void consumeI0165Message(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        storePriceMessageHandler.processMessage(record);
        acknowledgment.acknowledge();
        latch.countDown();
    }

}
