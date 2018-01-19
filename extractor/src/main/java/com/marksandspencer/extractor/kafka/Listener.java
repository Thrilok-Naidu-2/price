package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.PriceMessageHandler;
import com.marksandspencer.extractor.handler.StorePriceMessageHandler;
import com.marksandspencer.extractor.handler.WholesalePriceMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;


import java.util.concurrent.CountDownLatch;

public class Listener {

    @Autowired
    private PriceMessageHandler priceMessageHandler;

    @Autowired
    private StorePriceMessageHandler storePriceMessageHandler;

    @Autowired
    private WholesalePriceMessageHandler wholesalePriceMessageHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.i0020.topic}")
    public void consumeI0020Message(final ConsumerRecord<?, ?> record) {
        priceMessageHandler.processMessage(record);
        latch.countDown();
    }


    @KafkaListener(topics = "${kafka.i0165.topic}")
    public void consumeI0165Message(final ConsumerRecord<?, ?> record) {
        storePriceMessageHandler.processMessage(record);
        latch.countDown();
    }

    @KafkaListener(topics = "${kafka.i0036.topic}")
    public void consumeI0036Message(final ConsumerRecord<?, ?> record) {
        wholesalePriceMessageHandler.processMessage(record);
        latch.countDown();
    }

}
