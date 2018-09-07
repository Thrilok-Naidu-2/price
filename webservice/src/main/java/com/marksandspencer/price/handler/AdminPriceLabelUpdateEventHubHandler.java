package com.marksandspencer.price.handler;

import com.marksandspencer.domain.ChangeTypeEnums;
import com.marksandspencer.eventhub.service.EventHubService;
import com.marksandspencer.domain.EventMetaData;
import com.marksandspencer.domain.EventTrigger;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.event.EventEnums;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AdminPriceLabelUpdateEventHubHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String PATH_TO_RESOURCE = "/api/prices/v1/admin/labelType/";

	private static final String PRICE_UPDATE_TRIGGER = "Admin price end point update";

	private static final String LABEL_TYPE = "labelType";

	@Value("${eventhub.sendEvents}")
	private boolean sendEvents;

	@Value("${eventhub.sendAdminPriceLabelUpdateEvent}")
	private boolean sendAdminPriceLabelUpdateEvent;

	@Value("${kafka.handler.basePriceUrl}")
	private String baseUrl;

	@Autowired
	private EventHubService eventHubService;

	public AdminPriceLabelUpdateEventHubHandler(EventHubService eventHubService) {
		this.eventHubService = eventHubService;

	}

	public void process(final Price price, final List<ProductAdminPriceLabel> productAdminPriceLabelList) {
		if (sendAdminPriceLabelUpdateEvent ) {
			logger.info("Sending event to event hub");
			Map<String, String> changedAttributesMap = new HashMap<>();
			for (ProductAdminPriceLabel productAdminPriceLabel : productAdminPriceLabelList) {
				changedAttributesMap.put(LABEL_TYPE, productAdminPriceLabel.getLabelType());
			}

			if (changedAttributesMap.size() > 0) {
				emitUpdateEvent(buildUpdateEvent(price, changedAttributesMap));
			}
		}
	}

	private Map<String, String> buildChangedAttributesMap(ProductAdminPriceLabel productAdminPriceLabel) {
		Map<String, String> changedAttributesMap = new HashMap<>();
		changedAttributesMap.put("labelType", productAdminPriceLabel.getLabelType());
		return changedAttributesMap;
	}


	private EventMetaData buildUpdateEvent(Price price, Map changedAttributes) {

	    EventMetaData eventMetaData = new EventMetaData();

//		EventTrigger eventTrigger = new EventTrigger();
//		//TODO
//		eventTrigger.setSourceTriggerID(price.getProductId());
//		eventTrigger.setTrigger(PRICE_UPDATE_TRIGGER);
//		eventTrigger.setTriggerTimestamp(String.valueOf(price.getLastUpdated()));


		eventMetaData.setChangedAttributes(changedAttributes);
		eventMetaData.setId(price.getProductId());
		eventMetaData.setUrl(generateUri(price));
//		eventMetaData.setEventTrigger(eventTrigger);

		return eventMetaData;

	}


	protected void emitUpdateEvent(final EventMetaData eventMetaData) {

		try {
			String eventType = EventEnums.ADMIN_PRICE_LABEL_UPDATE_EVENT.value();
			logger.info("Sending event " + eventType);
			eventHubService.sendEvent(eventMetaData, eventType, ChangeTypeEnums.UPDATE);

		} catch (Exception e) {
			logger.error("Error Thrown in Event Hub " + e.getMessage());
		}

	}

	private String generateUri(final Price price) {
		final String apiKey = baseUrl + PATH_TO_RESOURCE + price.getProductId();
		return apiKey;
	}




}
