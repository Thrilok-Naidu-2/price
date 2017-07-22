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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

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

	public void processMessage(final ConsumerRecord<?, ?> record) {
		I0020Message i0020Message = null;
		try {
			logger.info("Reading message from Kafka at offset " + record.offset());
			String xmlMessage = (String) record.value();
			i0020Message = i0020Parser.parse(xmlMessage);
			logger.info("Message successfully read from Kafka at offset " + record.offset());
		} catch (Exception e) {
			logger.info("Message unsuccessfully read from Kafka at offset " + record.offset());
			logger.info(e.getMessage());
		}

		String messageId = "";

		if (i0020Message != null && i0020Message.getHeader() != null) {
			messageId = i0020Message.getHeader().getMessageId();
			logger.info("Parsing message with Kafka offset " + record.offset() + " The Message ID: " + messageId);
		} else {
			logger.info("Parsing message with Kafka offset " + record.offset() + " No Message ID found");
		}

		List<Price> priceList = Collections.emptyList();

		try {
			priceList = priceExtractor.parse(i0020Message);
			logger.info("Successfully parsed record with Message ID: " + ( messageId != null ? messageId : "" ));
		} catch (Exception e) {
			logger.info("Unsuccessfully parsed record with Message ID: " + ( messageId != null ? messageId : "" ));
			logger.info(e.getMessage());
		}

		final int priceSize = ( priceList != null ? priceList.size() : 0 );

		logger.info( priceSize + " prices found. Now attempting to save all " + priceSize + " prices found");

		if (priceSize > 0) {
			int index = 1;
			for (Price price: priceList) {
				logger.info("Storing Price " + index + " of " + priceSize + " prices found. The current price's productID is: " + price.getProductId());
				processLatestPrices(price, record.offset());
				index++;
			}
		}
	}

	private void processLatestPrices(final Price latestPrice, final long offset) {
		final Price existingPrice = priceRepository.findByProductId(latestPrice.getProductId());
		if (checkPriceIsLatest( latestPrice, existingPrice)) {
			pricePersister.savePrice(latestPrice);
		}
		else {
			logger.info("ProductId : " + latestPrice.getProductId()+ " at Offset :" + offset + " out of sequence");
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
