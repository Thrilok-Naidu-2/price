package com.marksandspencer.price.handler;

import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.price.domain.event.EventEnums;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.EventMessageHandlerException;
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

    @Value("${kafka.handler.basePriceUrl}")
    private String baseUrl;

    @Autowired
    private KafkaEventHubService kafkaEventHubService;

    public AdminPriceLabelUpdateEventHubHandler(KafkaEventHubService kafkaEventHubService) {
        this.kafkaEventHubService = kafkaEventHubService;

    }

    public void process(final String productId, final List<ProductAdminPriceLabel> productAdminPriceLabelList) {
        logger.info("Sending event to event hub");
        Map<String, String> changedAttributesMap = new HashMap<>();
        for (ProductAdminPriceLabel productAdminPriceLabel : productAdminPriceLabelList) {
            changedAttributesMap.put(LABEL_TYPE, productAdminPriceLabel.getLabelType());
        }

        if (changedAttributesMap.size() > 0) {
            emitUpdateEvent(buildUpdateEvent(productId, changedAttributesMap));
        }

    }


    private EventMetaData buildUpdateEvent(String productId, Map changedAttributes) {

        EventMetaData eventMetaData = new EventMetaData();
        eventMetaData.setChangedAttributes(changedAttributes);
        eventMetaData.setId(productId);
        eventMetaData.setUrl(generateUri());

        return eventMetaData;

    }


    protected void emitUpdateEvent(final EventMetaData eventMetaData) {

        try {
            String eventType = EventEnums.ADMIN_PRICE_LABEL_UPDATE_EVENT.value();
            logger.info("Sending event " + eventType);
            kafkaEventHubService.sendEvent(eventMetaData, eventType, ChangeTypeEnums.UPDATE);

        } catch (Exception e) {
            logger.error("Error Thrown in Event Hub " + e.getMessage());
            throw new EventMessageHandlerException("Error occurred while processing the admin price label update request for Product", e);

        }

    }

    private String generateUri() {
        final String apiKey = baseUrl + PATH_TO_RESOURCE;
        return apiKey;
    }


}
