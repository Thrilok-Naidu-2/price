package com.marksandspencer.extractor.kafka;


import com.marksandspencer.extractor.handler.KafkaMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;

@Component
public class Listener {

    private static final Logger LOGGER = LoggerFactory.getLogger(Listener.class);

    @Value("${spring.kafka.topic}")
    private String topic;

    private KafkaMessageHandler kafkaMessageHandler;

    @Autowired
    public Listener(final KafkaMessageHandler kafkaMessageHandler) {
        this.kafkaMessageHandler = kafkaMessageHandler;
    }

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${spring.kafka.topic}", groupId = "${spring.kafka.group}")
    public void consumeMessage(final ConsumerRecord<?, ?> consumerRecord, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(consumerRecord.offset()));
            LOGGER.debug("STARTED: Reading message from Kafka for topic: {}", topic);
            kafkaMessageHandler.process(consumerRecord);
        } catch (final Exception e) {
            LOGGER.warn("Kafka Message could not be processed: ", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }

}
