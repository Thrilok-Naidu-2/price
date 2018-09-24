package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.AdminPriceLabelUpdateEventMessage;
import com.marksandspencer.extractor.parser.UpdateEventMessageParser;
import com.marksandspencer.extractorevents.handler.MessageHandler;
import com.marksandspencer.extractorevents.kafka.Listener;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.slf4j.MDC;


public class PriceListener {

    @Autowired
    private MessageHandler kafkaMessageHandler;

    @Autowired
    private UpdateEventMessageParser updateEventMessageParser;

    @Autowired
    AdminPriceLabelUpdateEventMessage adminPriceLabelUpdateEventMessage;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MessageHandler kafkaMessageHandler = new MessageHandler(updateEventMessageParser, adminPriceLabelUpdateEventMessage);
            Listener genericListener = new Listener(kafkaMessageHandler);
            genericListener.listen(record, acknowledgment);
        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }


}
