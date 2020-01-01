package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.domain.kafka.Payload;
import com.marksandspencer.extractor.domain.persistence.Assortment;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
public abstract class GenericPriceParser<T extends BasePriceMessage> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());


	public PriceReconciliationData parse(final T message, String topic, long offset) {
		PriceReconciliationData priceReconciliationData = new PriceReconciliationData();
		I2789Message i2789Message = (I2789Message) message;
		final Payload payload = i2789Message.getPayload();
		if ((payload.getPrice() == null)) {
			logger.info(" Payload does not contain any price information.");
		}
		priceReconciliationData.setCreatedTimeStamp(i2789Message.getCreatedAt());
		priceReconciliationData.setMessageId(i2789Message.getMessageId());
		priceReconciliationData.setIdocNumber(i2789Message.getIdocNumber());
		priceReconciliationData.setOffset(offset);
		priceReconciliationData.setTopic(topic);
		Assortment assortment = new Assortment();
		assortment.setArticleNo(payload.getPrice().getProductId());
		assortment.setSiteNo(payload.getPrice().getNodeId());
		priceReconciliationData.setAssortment(assortment);
		logger.info("Successfully parsed message");
		return priceReconciliationData;
	}


}
