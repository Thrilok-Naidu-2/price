package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.exception.EventMessageHandlerException;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.service.AdminPriceService;
import com.marksandspencer.price.service.impl.AdminPriceServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("Admin Price Controller Test")
public class AdminPriceControllerTest {

    private static final String PRICE_PATH = "/api/prices/v1/admin/";

    private static final String POST_LABEL_TYPE_PATH = PRICE_PATH + "labelType/";

    private static final String PRODUCT_ID = "87654321";

    private static final String NO_PRICE_WITH_PRICE_ID_FOUND = "No price with price ID" + PRODUCT_ID + "found.";

    private static final String UNSUPPORTED_LABEL_TYPE = "Not a supported label type";

    private static final String LABEL_TYPE = "J";

    private static final String CONTRACT_RAML = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_GET_ADMIN_PRICE_PRICEID_200_JSON = CONTRACT_RAML + "/responses/get-admin-product-200.schema.json";

    private static final String CONTRACT_RAML_COMMON = CONTRACT_RAML + "/common";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = CONTRACT_RAML_COMMON + "/common-error-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_SUCCESS_JSON = CONTRACT_RAML_COMMON + "/common-success-response.schema.json";

    private static final AdminPrice defaultPrice = PriceFactory.getAdminPrice();

    private static final MessageResponse labelTypePostSuccess = new MessageResponse("The label type of product with ID " + PRODUCT_ID + " has successfully been updated to " + LABEL_TYPE);

    private static final String HEADER_CONTENT_TYPE = "CONTENT_TYPE";

    private static final String PATH = "PATH";

    private static final String BODY = "BODY";

    private static final String STATUS_CODE = "STATUS_CODE";

    private static final String SCHEMA = "SCHEMA";

    private static final String POST_LABEL_TYPE_BODY_JSON = "{\"labelType\": \"J\"}";

    private final AdminPriceService adminPriceService = mock(AdminPriceServiceImpl.class);

    private final Map<String, String> request = new HashMap<>();

    private final Map<String, String> expected = new HashMap<>();

    private static final String EVENT_UPDATE_ERROR_MESSAGE = "Error occurred while processing the admin price label update request";

    @BeforeEach
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new AdminPriceController(adminPriceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    @DisplayName("Should Get Price By Product Id For Json")
    public void shouldGetPriceByProductIdForJson() {
        when(adminPriceService.getAdminPriceByProductId(PRODUCT_ID)).thenReturn(defaultPrice);
        given().accept(MediaType.APPLICATION_JSON_VALUE).when().get(PRICE_PATH + PRODUCT_ID).then().statusCode(HttpStatus.OK.value()).body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_ADMIN_PRICE_PRICEID_200_JSON));
    }

    @Test
    @DisplayName("Should Get 404 For Unavailable Price By Prod Id")
    public void shouldGet404ForUnavailablePriceByProdId() {
        when(adminPriceService.getAdminPriceByProductId(PRODUCT_ID)).thenThrow(new NoPriceFoundException(NO_PRICE_WITH_PRICE_ID_FOUND));
        given().accept(MediaType.APPLICATION_JSON_VALUE).when().get(PRICE_PATH + PRODUCT_ID).then().statusCode(HttpStatus.NOT_FOUND.value()).body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    @DisplayName("Should Post Label Type For Json")
    public void shouldPostLabelTypeForJson() {
        when(adminPriceService.updateLabelType(PRODUCT_ID, LABEL_TYPE)).thenReturn(labelTypePostSuccess);
        withRequest(HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        withRequest(PATH, POST_LABEL_TYPE_PATH + PRODUCT_ID);
        withRequest(BODY, POST_LABEL_TYPE_BODY_JSON);
        expect(STATUS_CODE, Integer.toString(HttpStatus.OK.value()));
        expect(SCHEMA, CONTRACT_RAML_RESPONSES_SUCCESS_JSON);
        postAndExpectJsonResponse();
    }

    @Test
    @DisplayName("Should Get 404 For Post Label Type With Unavailable Product Id For Json")
    public void shouldGet404ForPostLabelTypeWithUnavailableProductIdForJson() {
        when(adminPriceService.updateLabelType(PRODUCT_ID, LABEL_TYPE)).thenThrow(new NoPriceFoundException(NO_PRICE_WITH_PRICE_ID_FOUND));
        withRequest(HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        withRequest(PATH, POST_LABEL_TYPE_PATH + PRODUCT_ID);
        withRequest(BODY, POST_LABEL_TYPE_BODY_JSON);
        expect(STATUS_CODE, Integer.toString(HttpStatus.NOT_FOUND.value()));
        expect(SCHEMA, CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON);
        postAndExpectJsonResponse();
    }

    @Test
    @DisplayName("Should Get 400 For Post Label Type With Unsupported Label Type For Json")
    public void shouldGet400ForPostLabelTypeWithUnsupportedLabelTypeForJson() {
        when(adminPriceService.updateLabelType(PRODUCT_ID, LABEL_TYPE)).thenThrow(new IllegalArgumentException(UNSUPPORTED_LABEL_TYPE));
        withRequest(HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        withRequest(PATH, POST_LABEL_TYPE_PATH + PRODUCT_ID);
        withRequest(BODY, POST_LABEL_TYPE_BODY_JSON);
        expect(STATUS_CODE, Integer.toString(HttpStatus.BAD_REQUEST.value()));
        expect(SCHEMA, CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON);
        postAndExpectJsonResponse();
    }

    @Test
    @DisplayName("Should Return 500 If Admin Price Label Update Fail")
    public void shouldReturn500IfAdminPriceLabelUpdateFail() {
        when(adminPriceService.updateLabelType(PRODUCT_ID, LABEL_TYPE)).thenThrow(new EventMessageHandlerException(EVENT_UPDATE_ERROR_MESSAGE));
        withRequest(HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        withRequest(PATH, POST_LABEL_TYPE_PATH + PRODUCT_ID);
        withRequest(BODY, POST_LABEL_TYPE_BODY_JSON);
        expect(STATUS_CODE, "500");
        expect(SCHEMA, CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON);
        postAndExpectJsonResponse();
    }

    private void withRequest(final String key, final String value) {
        request.put(key, value);
    }

    private void expect(final String key, final String value) {
        expected.put(key, value);
    }

    private void postAndExpectJsonResponse() {
        given().contentType(request.get(HEADER_CONTENT_TYPE)).accept(MediaType.APPLICATION_JSON_VALUE).body(request.get(BODY)).when().post(request.get(PATH)).then().statusCode(Integer.parseInt(expected.get(STATUS_CODE))).body(matchesJsonSchemaInClasspath(expected.get(SCHEMA)));
    }
}
