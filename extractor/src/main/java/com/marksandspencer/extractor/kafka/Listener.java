package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.exception.ExceptionConstant;
import com.marksandspencer.extractor.exception.KafkaReadException;
import com.marksandspencer.extractor.handler.PriceMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import java.util.concurrent.CountDownLatch;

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

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @KafkaListener(topics = "#{kafkaTopics.getTopics()}")
    public void consumeMessage(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
       try {
           priceMessageHandler.handleMessage(record);
           acknowledgment.acknowledge();
           latch.countDown();
       }
       catch (KafkaReadException exception){
           if(exception.getErrorCode().equals(ExceptionConstant.KAFKA_READ_ERROR)) {
               logger.warn(exception.getMessage());
               acknowledgment.acknowledge();
               latch.countDown();
           }
       }
    }

}
