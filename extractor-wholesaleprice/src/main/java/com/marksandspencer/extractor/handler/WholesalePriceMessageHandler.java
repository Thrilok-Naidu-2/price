package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.parser.I0036Parser;
import com.marksandspencer.extractor.parser.WholesalePriceExtractor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public class WholesalePriceMessageHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private I0036Parser i0036Parser;

	@Autowired
	private WholesalePriceExtractor wholesalePriceExtractor;

	@Autowired
	private PriceMessageUpdateHandler priceMessageUpdateHandler;

	public void processMessage(final ConsumerRecord<?, ?> record) {
		try {
			I0036Message i0036Message = getI0036Message(record);

			logMessageId(i0036Message);

			List<Price> priceList = generatePriceFromI0036Message(i0036Message);

			priceMessageUpdateHandler.processPrice(priceList);

		} finally {
			MDC.clear();
		}
	}

	private I0036Message getI0036Message(final ConsumerRecord<?, ?> record) {
		I0036Message i0036Message = null;
		try {
			MDC.put("transactionId", UUID.randomUUID().toString());
			MDC.put("offset", Objects.toString(Long.valueOf(record.offset())));
			MDC.put("topic", record.topic());

			logger.info("Reading message from Kafka");
			String xmlMessage = (String) record.value();
			i0036Message = i0036Parser.parse(xmlMessage);
			logger.info("Message successfully read from Kafka");
		} catch (Exception exception) {
			logger.error("Message unsuccessfully read from Kafka", exception);
			throw new RuntimeException("Message unsuccessfully read from Kafka", exception);
		}
		return i0036Message;
	}

	private void logMessageId(I0036Message i0036Message) {
		String messageId = "";

		if (i0036Message != null && i0036Message.getHeader() != null) {
			messageId = i0036Message.getHeader().getMessageId();
			MDC.put("messageId", messageId);
			logger.info("Parsing message");
		} else {
			logger.info("Parsing message. No Message ID found");
		}
	}

	private List<Price> generatePriceFromI0036Message(I0036Message i0036Message) {
		List<Price> priceList = Collections.emptyList();
		try {
			priceList = wholesalePriceExtractor.parse(i0036Message);
			logger.info("Successfully parsed message");
		} catch (Exception exception) {
			logger.error("Unsuccessfully parsed message", exception);
			throw new RuntimeException("Unsuccessfully parsed message", exception);
		}
		return priceList;
	}
}