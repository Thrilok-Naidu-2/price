package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.MessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import java.util.concurrent.CountDownLatch;

public class Listener {

    @Autowired
    @Qualifier("UpdateEventMessageHandler")
    private MessageHandler kafkaMessageHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MDC.put("offset", String.valueOf(record.offset()));
            kafkaMessageHandler.process(record);

            latch.countDown();
        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

}
