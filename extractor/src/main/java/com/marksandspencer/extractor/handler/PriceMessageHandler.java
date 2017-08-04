package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.parser.I0020Parser;
import com.marksandspencer.extractor.parser.PriceExtractor;
import com.marksandspencer.extractor.parser.PricePersister;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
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

	@Autowired
	private PriceRepository priceRepository;

	public void processMessage(final ConsumerRecord<?, ?> record) throws Exception {
		try {
			I0020Message i0020Message = null;
			try {
				MDC.put("transactionId", UUID.randomUUID().toString());
				MDC.put("offset", Objects.toString(Long.valueOf(record.offset())));
				logger.info("Reading message from Kafka");
				String xmlMessage = (String) record.value();
				i0020Message = i0020Parser.parse(xmlMessage);
				logger.info("Message successfully read from Kafka");
			} catch (Exception exception) {
				logger.error("Message unsuccessfully read from Kafka", exception);
				throw new Exception("Message unsuccessfully read from Kafka", exception);
			}

			String messageId = "";

			if (i0020Message != null && i0020Message.getHeader() != null) {
				messageId = i0020Message.getHeader().getMessageId();
				MDC.put("messageId", messageId);
				logger.info("Parsing message");
			} else {
				logger.info("Parsing message. No Message ID found");
			}

			List<Price> priceList = Collections.emptyList();

			try {
				priceList = priceExtractor.parse(i0020Message);
				logger.info("Successfully parsed record");
			} catch (Exception exception) {
				logger.error("Unsuccessfully parsed record", exception);
				throw new Exception("Unsuccessfully parsed record", exception);
			}

			final int priceSize = (priceList != null ? priceList.size() : 0);

			logger.info(priceSize + " prices found. Now attempting to save all " + priceSize + " prices found");

			if (priceSize > 0) {
				int index = 1;
				for (Price price: priceList) {
					MDC.put("productID", price.getProductId());
					logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
					processLatestPrices(price);
					index++;
				}
			}
		} finally {
			MDC.clear();
		}
	}

	private void processLatestPrices(final Price latestPrice) {
		try {
			final Price existingPrice = priceRepository.findByProductId(latestPrice.getProductId());
			if (checkPriceIsLatest(latestPrice, existingPrice)) {
				pricePersister.savePrice(latestPrice);
			} else {
				logger.warn("ProductId out of sequence");
			}
		} catch ( Exception  exception) {
			logger.error("Exception while saving or updating Price", exception);
		}
	}

	private boolean checkPriceIsLatest(final Price latestPrice, final Price existingPrice) {
		if (existingPrice == null) {
			return true;
		}
		final LocalDateTime latestPriceCreatedTimeStamp = latestPrice.getCreatedTimeStamp();
		final LocalDateTime existingPriceCreationTimestamp = existingPrice.getCreatedTimeStamp();
		return existingPriceCreationTimestamp == null || (latestPriceCreatedTimeStamp != null && latestPriceCreatedTimeStamp.isAfter(existingPriceCreationTimestamp));
	}
}
