package com.marksandspencer.extractor.kafka;


import com.marksandspencer.extractor.domain.event.MongoEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${spring.kafka.eventTopic:}")
    private String eventTopicName;

    private final KafkaTemplate<String, MongoEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(final KafkaTemplate<String, MongoEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public MongoEvent sendMessage(final MongoEvent priceEvent) throws Exception {
        try {
            ProducerRecord producerRecord = new ProducerRecord(eventTopicName, priceEvent);
            producerRecord.headers().add("collection", priceEvent.getNs().getColl().getBytes(StandardCharsets.UTF_8));
            Future<SendResult<String, MongoEvent>> record = kafkaTemplate.send(producerRecord);
            RecordMetadata metaData = record.get().getRecordMetadata();
            logger.info("Sending event with Id {} to offset: {} of partition: {}", priceEvent.getId().getData(), metaData.offset(), metaData.partition());
            kafkaTemplate.flush();
        } catch (Exception exception) {
            logger.error("Kafka processing failed for event wiht Id " + priceEvent.getId().getData(), exception);
            throw exception;
        }
        return priceEvent;
    }
}
