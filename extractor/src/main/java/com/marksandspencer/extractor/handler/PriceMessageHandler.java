package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.parser.I0020Parser;
import com.marksandspencer.extractor.parser.PriceExtractor;
import com.marksandspencer.extractor.parser.PricePersister;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.jboss.logging.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class PriceMessageHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private I0020Parser i0020Parser;

	@Autowired
	private PricePersister pricePersister;

	@Autowired
	private PriceExtractor priceExtractor;

	public void processMessage(final ConsumerRecord<?, ?> record) {
		try {
			I0020Message i0020Message = null;
			try {
				MDC.put("transactionId", UUID.randomUUID().toString());
				MDC.put("offset", record.offset());
				logger.info("Reading message from Kafka");
				String xmlMessage = (String) record.value();
				i0020Message = i0020Parser.parse(xmlMessage);
				logger.info("Message successfully read from Kafka");
			} catch (Exception e) {
				logger.info("Message unsuccessfully read from Kafka");
				logger.info(e.getMessage());
			}

			String messageId = "";

			if (i0020Message != null && i0020Message.getHeader() != null) {
				messageId = i0020Message.getHeader().getMessageId();
				MDC.put("messageId", messageId);
				logger.info("Parsing message");
			} else {
				logger.info("Parsing message. No Message ID found");
			}

			List<Price> priceList = null;

			try {
				priceList = priceExtractor.parse(i0020Message);
				logger.info("Successfully parsed record");
			} catch (Exception e) {
				logger.info("Unsuccessfully parsed record");
				logger.info(e.getMessage());
			}

			final int priceSize = (priceList != null ? priceList.size() : 0);

			logger.info(priceSize + " prices found. Now attempting to save all " + priceSize + " prices found");

			pricePersister.savePrice(priceList);
		} finally {
			MDC.clear();
		}
	}
}
