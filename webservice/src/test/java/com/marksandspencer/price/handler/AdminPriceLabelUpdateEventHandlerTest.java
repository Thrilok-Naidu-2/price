package com.marksandspencer.price.handler;

import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.price.controller.AdminPriceController;
import com.marksandspencer.price.domain.event.AdminPriceLabelUpdateEvent;
import com.marksandspencer.price.domain.event.EventType;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.EventMessageHandlerException;
import com.marksandspencer.price.kafka.KafkaMessageSender;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static java.util.Arrays.asList;
import static junit.framework.TestCase.assertNotNull;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
@DisplayName("Admin Price Label Update Event Handler Test")
public class AdminPriceLabelUpdateEventHandlerTest {

    private static final String PRODUCT_ID = "87654321";

    private static final String LABEL_TYPE = "J";

    private static final String EVENT_NAME = "AdminPriceLabelUpdate";

    private static final String URL = "price-service.dev.platform.mnscorp.net";

    private static final String RESOURCE_PATH = "/api/prices/v1/admin/labelType/";

    private static final String ADMIN_PRICE_LABEL_SCHEMA_JSON_PATH = "/contract/raml/responses/admin-price-label-update-event.schema.json";

    private static final String ADMIN_PRICE_LABEL_SCHEMA_JSON_URL = AdminPriceController.class.getResource(ADMIN_PRICE_LABEL_SCHEMA_JSON_PATH).toString();

    private static final String BASE_URL = "baseUrl";

    @Mock
    private KafkaMessageSender kafkaMessageSender;

    @InjectMocks
    private AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler;

    @Test
    @DisplayName("Test Admin Price Label Update Event Message As Expected")
    public void testAdminPriceLabelUpdateEventMessageAsExpected() throws Exception {
        List<ProductAdminPriceLabel> productAdminPriceLabelList = buildAdminPriceLabelAndSetHandlerValues();
        final AdminPriceLabelUpdateEvent adminPriceLabelUpdateEvent = adminPriceLabelUpdateEventHandler.buildAdminPriceLabelUpdateEvent(productAdminPriceLabelList);
        assertNotNull(adminPriceLabelUpdateEvent.getEventId());
        assertThat(adminPriceLabelUpdateEvent.getEventName(), is(EVENT_NAME));
        assertNotNull(adminPriceLabelUpdateEvent.getEventTime());
        assertThat(adminPriceLabelUpdateEvent.getEventUrl(), is(URL + RESOURCE_PATH));
        assertThat(adminPriceLabelUpdateEvent.getEventType(), is(EventType.UPDATE.toString()));
        assertThat(adminPriceLabelUpdateEvent.getEventMessages().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(adminPriceLabelUpdateEvent.getEventMessages().get(0).getLabelType(), is(LABEL_TYPE));
        final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(adminPriceLabelUpdateEvent, ADMIN_PRICE_LABEL_SCHEMA_JSON_URL);
        assertTrue(report.isSuccess());
    }

    @Test
    @DisplayName("Test Event Handler When Expected Attributes Are Passed")
    public void testEventHandlerWhenExpectedAttributesArePassed() throws Exception {
        List<ProductAdminPriceLabel> productAdminPriceLabelList = buildAdminPriceLabelAndSetHandlerValues();
        adminPriceLabelUpdateEventHandler.sendEventMessage(productAdminPriceLabelList);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    @DisplayName("Test Event Handler When Exception Is Thrown")
    public void testEventHandlerWhenExceptionIsThrown() throws Exception {
        List<ProductAdminPriceLabel> productAdminPriceLabelList = buildAdminPriceLabelAndSetHandlerValues();
        when(kafkaMessageSender.sendMessage(any())).thenThrow(new Exception());
        try {
            adminPriceLabelUpdateEventHandler.sendEventMessage(productAdminPriceLabelList);
            fail();
        } catch (EventMessageHandlerException e) {
            assertEquals(e.getMessage(), "Error occurred while processing the admin price label update request for Product");
        }
    }

    private List<ProductAdminPriceLabel> buildAdminPriceLabelAndSetHandlerValues() {
        List<ProductAdminPriceLabel> productAdminPriceLabelList = asList(new ProductAdminPriceLabel(PRODUCT_ID, LABEL_TYPE));
        setField(adminPriceLabelUpdateEventHandler, BASE_URL, URL);
        return productAdminPriceLabelList;
    }
}
