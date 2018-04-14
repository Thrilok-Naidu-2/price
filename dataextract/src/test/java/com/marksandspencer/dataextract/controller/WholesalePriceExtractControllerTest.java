package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.dataextract.service.DataExtractService;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WholesalePriceExtractControllerTest {

    private static final String WHOLESALE_PRICE_DATAEXTRACT_PATH = "/api/prices/v1/dataextract/wholesalepricelist";

    private static final String SALESORG_VALUE = "6000";

    private static final String INVALID_SALESORG_VALUE = "6001";

    private static final String PRICELIST_VALUE = "21";

    private static final String SALESORG = "salesOrg";

    private static final String PRICELIST = "priceList";

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String SAS_TEST_ZIPPED_URL = "https://sastestzippedurl";

    private static final HttpStatus ANY_STATUS_CODE = HttpStatus.ACCEPTED;

    private static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    private static final int HTTP_CODE_NOT_FOUND_ERROR = 404;

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final OngoingResponse DUMMY_RESPONSE = new OngoingResponse(STARTED, SAS_TEST_URL, SAS_TEST_ZIPPED_URL, CURRENT_TIME, EXPECTED_AT);

    @Mock
    protected DataExtractService dataExtractService = mock(DataExtractService.class);

    protected ResponseBuilder responseBuilder = mock(ResponseBuilder.class);

    protected DataExtractStatus dataExtractStatus;

    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new WholesalePriceExtractController(dataExtractService, responseBuilder)).setCustomArgumentResolvers().setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldReturnResponseBasedOnWholesaleDataExtractStatus() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE)).thenReturn(dataExtractStatus);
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
    public void shouldReturnErrorMessageForWholesaleDataExtractException() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(SALESORG_VALUE, PRICELIST_VALUE)).thenThrow(new NullPointerException(TEST_EXCEPTION_MESSAGE));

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
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(SALESORG, INVALID_SALESORG_VALUE)
                .queryParam(PRICELIST, PRICELIST_VALUE)
        .when()
                .get(WHOLESALE_PRICE_DATAEXTRACT_PATH)
        .then()
                .statusCode(HTTP_CODE_NOT_FOUND_ERROR);

        verify(dataExtractService, never()).extractDataBySalesOrg(anyString(), anyString());
    }

    private String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }
}
