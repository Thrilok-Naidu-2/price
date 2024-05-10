package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.A11Report;
import com.marksandspencer.extractor.exception.KafkaException;
import com.marksandspencer.extractor.exception.TprPriceHandlerException;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {


    ObjectMapper objectMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageParser(final ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public A11Report unmarshal(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(consumerRecord.offset()));
            logger.debug("Reading message from Kafka");
            A11Report a11Report = objectMapper.readValue(consumerRecord.value().toString(), A11Report.class);
            logger.info("Message successfully read from Kafka");
            return a11Report;
        } catch (KafkaException e) {
            logger.error("Kafka Exception Error", e);

        } catch (Exception e) {
            throw new TprPriceHandlerException("Message unsuccessfully read from Kafka due to invalid JSON.", e);
        }
        return null;
    }
}