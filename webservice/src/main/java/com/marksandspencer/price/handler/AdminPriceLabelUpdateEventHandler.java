package com.marksandspencer.price.handler;

import com.marksandspencer.price.domain.event.Event;
import com.marksandspencer.price.domain.event.EventType;
import com.marksandspencer.price.domain.event.AdminPriceLabelUpdateEvent;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.EventMessageHandlerException;
import com.marksandspencer.price.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;



@Component
public class AdminPriceLabelUpdateEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${kafka.handler.basePriceUrl}")
	private String baseUrl;

	private static final String EVENT_NAME = "AdminPriceLabelUpdate";


	private final KafkaMessageSender kafkaMessageSender;

	private static final String PATH_TO_RESOURCE = "/api/prices/v1/admin/labelType/";


	@Autowired
	public AdminPriceLabelUpdateEventHandler(KafkaMessageSender kafkaMessageSender) {
		this.kafkaMessageSender = kafkaMessageSender;

	}

	public void sendEventMessage(final List<ProductAdminPriceLabel> productAdminPriceLabelList) {

		final Event adminPriceLabelUpdateEvent = buildAdminPriceLabelUpdateEvent(productAdminPriceLabelList);
		try {
			logger.info("Sending AdminPriceLabelUpdate Event to Kafka for Update:" + adminPriceLabelUpdateEvent.toString());

			kafkaMessageSender.sendMessage(adminPriceLabelUpdateEvent);
		} catch (Exception e) {
			logger.warn("Error occurred in Kafka while processing the admin price label update request for Product", e);
			throw new EventMessageHandlerException("Error occurred while processing the admin price label update request for Product", e);
		}

	}

	protected AdminPriceLabelUpdateEvent buildAdminPriceLabelUpdateEvent(final List<ProductAdminPriceLabel> productAdminPriceLabelList) {
		final AdminPriceLabelUpdateEvent adminPriceLabelUpdateEvent = new AdminPriceLabelUpdateEvent();
		UUID eventId = UUID.randomUUID();
		adminPriceLabelUpdateEvent.setEventId(eventId.toString());
		adminPriceLabelUpdateEvent.setEventName(EVENT_NAME);
		adminPriceLabelUpdateEvent.setEventType(EventType.UPDATE.toString());
		adminPriceLabelUpdateEvent.setEventTime(Instant.now());

		final List<AdminPriceLabelUpdateEvent.EventMessage> eventMessages = productAdminPriceLabelList.stream().map(this::buildEventMessage).collect(toList());

		adminPriceLabelUpdateEvent.setEventMessages(eventMessages);

		adminPriceLabelUpdateEvent.setEventUrl(generateUri());

		return adminPriceLabelUpdateEvent;
	}

	private AdminPriceLabelUpdateEvent.EventMessage buildEventMessage(final ProductAdminPriceLabel productAdminPriceLabel) {
		return new AdminPriceLabelUpdateEvent.EventMessage(productAdminPriceLabel.getProductId(), productAdminPriceLabel.getLabelType());
	}

	private String generateUri() {
		final String url = baseUrl + PATH_TO_RESOURCE;
		return url;
	}

}

