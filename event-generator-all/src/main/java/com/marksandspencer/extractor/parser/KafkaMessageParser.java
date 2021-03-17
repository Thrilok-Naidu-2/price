package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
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

	public RawPriceEvent unmarshalProductMessage(final ConsumerRecord<?, ?> record) {
		RawPriceEvent rawProductEvent = null;
		try {
			MDC.put("transactionId", UUID.randomUUID().toString());
			MDC.put("offset", Objects.toString(record.offset()));
			//logger.info("Reading message from Kafka");
			rawProductEvent = objectMapper.readValue(record.value().toString(), RawPriceEvent.class);

			//logger.info("Message successfully read from Kafka");
		} catch (Exception e) {
			logger.error("Message unsuccessfully read from Kafka due to invalid json.", e);
		}
		return rawProductEvent;

	}
}
