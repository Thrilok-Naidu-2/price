package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.domain.kafka.Payload;
import com.marksandspencer.extractor.domain.persistence.Assortment;
import com.marksandspencer.extractor.domain.persistence.PriceMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;


@Component
public abstract class GenericPriceParser<T extends BasePriceMessage> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());


	public PriceMetadata parse(final T message, String topic, long offset) {
		PriceMetadata priceMetadata = new PriceMetadata();
		I2789Message i2789Message = (I2789Message) message;
		final Payload payload = i2789Message.getPayload();
		if ((payload.getPrice() == null)) {
			logger.info(" Payload does not contain any price information.");
		}
		priceMetadata.setCreatedTimeStamp(i2789Message.getCreatedAt());
		priceMetadata.setIdocNumber(i2789Message.getIdocNumber());
		priceMetadata.setOffset(offset);
		priceMetadata.setTopic(topic);
		Assortment assortment = new Assortment();
		assortment.setMessageId(i2789Message.getMessageId());
		assortment.setArticleNo(payload.getPrice().getProductId());
		assortment.setSiteNo(payload.getPrice().getNodeId());
		priceMetadata.setAssortmentList(Arrays.asList(assortment));
		logger.info("Successfully parsed message");
		return priceMetadata;
	}


}
