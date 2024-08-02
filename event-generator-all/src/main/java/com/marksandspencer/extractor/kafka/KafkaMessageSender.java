package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.Price;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.exception.PriceEventException;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${spring.kafka.dest-event-topic}")
    private String topic;

    private final KafkaTemplate<String, PriceEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(final KafkaTemplate<String, PriceEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public PriceEvent sendMessage(final PriceEvent priceEvent) throws PriceEventException {
        try {

            Price price = priceEvent.getData();
            logger.info("price {}", price);
            String nodeId = price.getPriceHierarchy().getNodeId();
            logger.info("nodeId {}", nodeId);
            String assortmentListType = price.getAssortmentListType().value();
            logger.info("assortmentListType {}", assortmentListType);
            String level = price.getPriceHierarchy().getLevel().value();
            logger.info("level {}", level);

            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", priceEvent.getId(), topic);
            ProducerRecord<String, PriceEvent> producerRecord = new ProducerRecord<>(topic, priceEvent);
            producerRecord.headers().add("nodeId", nodeId.getBytes());
            producerRecord.headers().add("level", level.getBytes());
            producerRecord.headers().add("assortmentListType", assortmentListType.getBytes());
            if (logger.isInfoEnabled()) {
                logger.info("producerRecord {}", producerRecord);
                logger.info("producerRecord {}", producerRecord.headers());
            }
            Future<SendResult<String, PriceEvent>> priceProducerRecord = kafkaTemplate.send(producerRecord);
            RecordMetadata metadata = priceProducerRecord.get().getRecordMetadata();
            if (logger.isInfoEnabled()) {
                logger.info("Recording partition: {}, offset: {} , topic: {}", metadata.partition(), metadata.offset(), metadata.topic());
            }
            kafkaTemplate.flush();
        } catch (Exception exception) {
            logger.error("Kafka processing failed: {} {} {}",  exception.getMessage(), exception, exception.getStackTrace());
            Thread.currentThread().interrupt();
        }
        return priceEvent;
    }
}
