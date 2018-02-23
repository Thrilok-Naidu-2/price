package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.exception.InvalidSalesOrgException;
import com.marksandspencer.dataextract.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.dataextract.service.DataExtractService;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static com.marksandspencer.dataextract.configuration.Constant.RETAIL;
import static com.marksandspencer.dataextract.configuration.Constant.WHOLESALE;

public class PriceExtractControllerTest {

    private static final String RETAIL_PRICE_DATAEXTRACT_PATH = "/api/prices/v1/dataextract/retailpricelist?salesOrg=6000&priceList=21";

    private static final String WHOLESALE_PRICE_DATAEXTRACT_PATH = "/api/prices/v1/dataextract/wholesalepricelist?salesOrg=6000&priceList=21";

    private static final String SALESORG_VALUE = "6000";

    private static final String PRICELIST_VALUE = "21";

    private static final String SALESORG = "salesOrg";

    private static final String PRICELIST = "priceList";

    protected static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    protected static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    protected static final String SAS_TEST_URL = "https://sastesturl";

    protected static final HttpStatus ANY_STATUS_CODE = HttpStatus.ACCEPTED;

    protected static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    protected static final int HTTP_CODE_NOT_FOUND_ERROR = 404;

    protected static final String TEST_EXCEPTION_MESSAGE = "TestException";

    protected static final OngoingResponse DUMMY_RESPONSE = new OngoingResponse(STARTED, SAS_TEST_URL, CURRENT_TIME, EXPECTED_AT);

    @Mock
    protected MockMvc mockMvc;

    @Mock
    protected DataExtractService dataExtractService = mock(DataExtractService.class);

    protected ResponseBuilder responseBuilder = mock(ResponseBuilder.class);

    protected DataExtractStatus dataExtractStatus;

    /**
    @Before
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PriceListExtractController(dataExtractService, responseBuilder)).setCustomArgumentResolvers().setControllerAdvice(new RestResponseEntityExceptionHandler()).build();
        RestAssuredMockMvc.standaloneSetup(mockMvc);
    } **/


    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new PriceListExtractController(dataExtractService, responseBuilder)).setCustomArgumentResolvers().setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldReturnResponseForRetailDataExtractBasedOnStatus() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE, RETAIL)).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(SALESORG, SALESORG_VALUE)
                .queryParam(PRICELIST, PRICELIST_VALUE)
        .when()
                .get(RETAIL_PRICE_DATAEXTRACT_PATH)
        .then()
                .statusCode(HttpStatus.ACCEPTED.value())
                .body(matchesJsonSchema(asJson(DUMMY_RESPONSE)));
    }

    @Test
    public void shouldReturnResponseBasedOnWholesaleDataExtractStatus() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE, WHOLESALE)).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);


        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(SALESORG, SALESORG_VALUE)
                .queryParam(PRICELIST, PRICELIST_VALUE)
        .when()
                .get(WHOLESALE_PRICE_DATAEXTRACT_PATH)
        .then()
                .statusCode(HttpStatus.ACCEPTED.value())
                .body(matchesJsonSchema(asJson(DUMMY_RESPONSE)));
    }

    @Test
    public void shouldReturnErrorMessageForRetailDataExtractException() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE, RETAIL)).thenThrow(new NullPointerException(TEST_EXCEPTION_MESSAGE));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(SALESORG, SALESORG_VALUE)
                .queryParam(PRICELIST, PRICELIST_VALUE)
        .when()
                .get(WHOLESALE_PRICE_DATAEXTRACT_PATH)
        .then()
                .statusCode(HTTP_CODE_INTERNAL_SERVER_ERROR);
    }

    @Test
    public void shouldReturnErrorMessageForWholesaleDataExtractException() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE, WHOLESALE)).thenThrow(new NullPointerException(TEST_EXCEPTION_MESSAGE));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(SALESORG, SALESORG_VALUE)
                .queryParam(PRICELIST, PRICELIST_VALUE)
        .when()
                .get(WHOLESALE_PRICE_DATAEXTRACT_PATH)
        .then()
                .statusCode(HTTP_CODE_INTERNAL_SERVER_ERROR);
    }

    @Test
    public void shouldReturnUnsupportedSalesOrgMessageForWholesaleDataExtractException() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE, WHOLESALE)).thenThrow(new InvalidSalesOrgException("6000"));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(SALESORG, SALESORG_VALUE)
                .queryParam(PRICELIST, PRICELIST_VALUE)
        .when()
                .get(WHOLESALE_PRICE_DATAEXTRACT_PATH)
        .then()
                .statusCode(HTTP_CODE_NOT_FOUND_ERROR);
    }
    @Test
    public void shouldReturnUnsupportedSalesOrgMessageForRetailDataExtractException() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE, RETAIL)).thenThrow(new InvalidSalesOrgException("6000"));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(SALESORG, SALESORG_VALUE)
                .queryParam(PRICELIST, PRICELIST_VALUE)
        .when()
                .get(RETAIL_PRICE_DATAEXTRACT_PATH)
        .then()
                 .statusCode(HTTP_CODE_NOT_FOUND_ERROR);
    }

    protected String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }
}
