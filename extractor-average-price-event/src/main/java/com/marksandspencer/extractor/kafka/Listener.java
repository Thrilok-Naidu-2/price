package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractorevents.handler.MessageHandler;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;


@Service
public class Listener {

    @Autowired
    private MessageHandler kafkaMessageHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @KafkaListener(id = "${kafka.group}", topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> priceRecord, Acknowledgment acknowledgment) {
        try {
            GenericListener genericListener = new GenericListener(kafkaMessageHandler);
            genericListener.listen(priceRecord, acknowledgment);
        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }


}
