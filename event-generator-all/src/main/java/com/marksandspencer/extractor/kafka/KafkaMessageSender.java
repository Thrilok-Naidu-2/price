package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.Price;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${kafka.dest-event-topic}")
	private String topic;

	private final KafkaProducer kafkaProducer;

	@Autowired
	public KafkaMessageSender(final KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	public PriceEvent sendMessage(final PriceEvent priceEvent) throws Exception {
		try {

			Price price = priceEvent.getData().getPrice();
			String nodeId = price.getPriceHierarchy().getNodeId();
			String assortmentListType = price.getAssortmentListType().value();
			String level = price.getPriceHierarchy().getLevel().value();
			logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", priceEvent, topic);
			ProducerRecord producerRecord = new ProducerRecord(topic, priceEvent);
			producerRecord.headers().add("nodeId", nodeId.getBytes(StandardCharsets.UTF_8));
			producerRecord.headers().add("level", level.getBytes(StandardCharsets.UTF_8));
			producerRecord.headers().add("assortmentListType", assortmentListType.getBytes(StandardCharsets.UTF_8));
			Future<RecordMetadata> record = kafkaProducer.send(producerRecord);
			RecordMetadata messageMetaData = record.get();
			logger.info("Recording partition:" + messageMetaData.partition() + ", offset: " + messageMetaData.offset() + " , topic:" + messageMetaData.topic());
			kafkaProducer.flush();
		} catch (Exception exception) {
			logger.error("Kafka processing failed: " + exception.getMessage());
			throw exception;
		}
		return priceEvent;
	}
}
