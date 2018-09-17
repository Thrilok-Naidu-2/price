package com.marksandspencer.extractor.handler;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.KafkaEventMessage;
import com.marksandspencer.extractor.parser.MessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;



import java.util.Objects;


public class MessageHandler {

    @Autowired
    private ObjectMapper jacksonObjectMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private MessageParser parser;

    private KafkaEventMessage kafkaEventMessage;

    private Class messageClass;

    public MessageHandler(MessageParser parser, KafkaEventMessage kafkaEventMessage) {
        this.parser = parser;
        this.kafkaEventMessage = kafkaEventMessage;
    }

    public void process(ConsumerRecord<?, ?> record) {
        final KafkaEventMessage eventMessage = unmarshal(record);
        parser.parseAndSaveEventMessage(eventMessage);
    }

    private KafkaEventMessage unmarshal(ConsumerRecord<?, ?> record) {
        MDC.put("offset", Objects.toString(record.offset()));
        KafkaEventMessage eventMessage = null;
        try {
            eventMessage = jacksonObjectMapper.readValue((String) record.value(), kafkaEventMessage.getClass());
            logger.info("Event message parsed successfully");
        } catch (Exception e) {
            logger.error("Message Parsing Failed ", e);
        } finally {
            MDC.clear();
        }
        return eventMessage;
    }
}
