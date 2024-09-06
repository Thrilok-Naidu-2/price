package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class KafkaMessageParser {

    ObjectMapper objectMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProcessorUtils processorUtils;

    @Autowired
    public KafkaMessageParser(final ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public RawPriceEvent unmarshalPriceMessage(final ConsumerRecord<?, ?> eventRecord) {
        RawPriceEvent rawPriceEvent = null;
        try {
            MDC.put("RawTopicOffset", Objects.toString(eventRecord.offset()));
            logger.info("Reading message from Kafka");
            rawPriceEvent = objectMapper.readValue(eventRecord.value().toString(), RawPriceEvent.class);
            MDC.put("ResumeToken", rawPriceEvent.getId().getData());
            MDC.put("Product Id", rawPriceEvent.getDocumentKey().getId());
            MDC.put("NodeId", rawPriceEvent.getUpdateDescription() == null ? rawPriceEvent.getFullDocument().getLastUpdatedNodeId()
                    : processorUtils.getLastUpdatedNodeIdFromUpdatedFields(rawPriceEvent.getUpdateDescription().getUpdatedFields()));
            logger.info("Message successfully read from Kafka");
        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid json.", e);
        }
        return rawPriceEvent;

    }

}
