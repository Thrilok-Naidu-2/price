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

			Price price = priceEvent.getData();
			logger.info("price " + price);
			String nodeId = price.getPriceHierarchy().getNodeId();
			logger.info("nodeId " + nodeId);
			String assortmentListType = price.getAssortmentListType().value();
			logger.info("assortmentListType " + assortmentListType);
			String level = price.getPriceHierarchy().getLevel().value();
			logger.info("level " + level);
			ProducerRecord producerRecord = new ProducerRecord(topic, priceEvent);
			producerRecord.headers().add("nodeId", nodeId.getBytes());
			producerRecord.headers().add("level", level.getBytes());
			producerRecord.headers().add("assortmentListType", assortmentListType.getBytes());
			logger.info("producerRecord " + producerRecord);
			logger.info("producerRecord " + producerRecord.headers());
			Future<RecordMetadata> record = kafkaProducer.send(producerRecord);
			RecordMetadata messageMetaData = record.get();
			logger.info("Sending Event Message to offset: {} of partition: {} for Idoc: {} of nodeId: {} and productId: {}", messageMetaData.offset(), messageMetaData.partition(), priceEvent.getIdoc(), priceEvent.getData().getPriceHierarchy().getNodeId(),  priceEvent.getData().getProductId());
			kafkaProducer.flush();
		} catch (Exception exception) {
			logger.error("Kafka processing failed: " + exception.getMessage() + exception + exception.getStackTrace());
			throw exception;
		}
		return priceEvent;
	}
}
