package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.exception.ExceptionConstants;
import com.marksandspencer.extractor.exception.KafkaException;
import com.marksandspencer.extractor.handler.PriceMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.concurrent.CountDownLatch;

@Component
public class Listener {

    @Autowired
    private PriceMessageHandler priceMessageHandler;

    @Autowired(required = true)
    KafkaTopics kafkaTopics;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "#{kafkaTopics.getTopics()}", groupId = "${spring.kafka.group}")
    public void consumeMessage(final ConsumerRecord<?, ?> priceRecord, Acknowledgment acknowledgment) {
        try {
            priceMessageHandler.handleMessage(priceRecord);
            acknowledgment.acknowledge();
            latch.countDown();
        } catch (KafkaException exception) {
            if (exception.getErrorCode().equals(ExceptionConstants.KAFKA_READ_ERROR)) {
                acknowledgment.acknowledge();
                latch.countDown();
            }
        }
    }

}
