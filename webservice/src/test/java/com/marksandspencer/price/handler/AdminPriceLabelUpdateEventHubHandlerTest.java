package com.marksandspencer.price.handler;

import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.EventMessageHandlerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;


@ExtendWith(MockitoExtension.class)
public class AdminPriceLabelUpdateEventHubHandlerTest {

    private static final String PRODUCT_ID = "87654321";

    private static final String LABEL_TYPE = "J";

    private static final String SEND_EVENTS_FLAG = "sendAdminPriceLabelUpdateEvent";

    private static final String EVENT_NAME = "AdminPriceLabelUpdate";

    private static final String URL = "price-service.dev.platform.mnscorp.net";

    private static final String BASE_URL = "baseUrl";

    private Price price = new RetailPrice();

    @Mock
    private KafkaEventHubService kafkaEventHubService;

    @InjectMocks
    private AdminPriceLabelUpdateEventHubHandler adminPriceLabelUpdateEventHubHandler;


    List<ProductAdminPriceLabel> productAdminPriceLabelList;


    @BeforeEach
    public void before() {

        productAdminPriceLabelList = new ArrayList<>();
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(PRODUCT_ID, LABEL_TYPE);
        productAdminPriceLabelList.add(productAdminPriceLabel);

    }

    @Test
    public void testHandlerIfEventIsEmitted() throws Exception {
        setField(adminPriceLabelUpdateEventHubHandler, BASE_URL, URL);
        adminPriceLabelUpdateEventHubHandler.process(PRODUCT_ID, productAdminPriceLabelList);
        verify(kafkaEventHubService, times(1)).sendEvent(any(EventMetaData.class), eq(EVENT_NAME), eq(ChangeTypeEnums.UPDATE));
    }

    @Test
    public void testHandlerWhenExceptionIsThrown() {
        setField(adminPriceLabelUpdateEventHubHandler, BASE_URL, URL);
        doThrow(new IllegalStateException()).when(kafkaEventHubService).sendEvent(any(EventMetaData.class), anyString(), any(ChangeTypeEnums.class));

        try {
            adminPriceLabelUpdateEventHubHandler.process(PRODUCT_ID, productAdminPriceLabelList);
            fail();
        } catch (EventMessageHandlerException e) {
            assertEquals("Error occurred while processing the admin price label update request for Product", e.getMessage());

        }
    }

}
