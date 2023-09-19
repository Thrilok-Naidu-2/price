package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.PriceRequestBuilder;
import com.marksandspencer.dataextract.helper.PriceTypeValidator;
import com.marksandspencer.dataextract.service.ParallelDataextractService;

import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.hamcrest.Matchers.startsWith;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@DirtiesContext
public class ParallelPriceExtractControllerTest  {

    public static final String ERROR_MESSAGE_HEAD = "Internal Server Error. Reference: ";

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String TRANSACTION_ID = "a435345m9304op4234";

    private static final String SAS_TEST_ZIPPED_URL = "https://sastestzippedurl";

    private static final HttpStatus ANY_STATUS_CODE = HttpStatus.ACCEPTED;

    private static final String REST_URL_RETAIL_MERGED_PRICE = "/api/prices/v1/dataextract/retail?nodeId=1000";

    private static final String REST_URL_RETAIL_SALE_PRICE = "/api/prices/v1/dataextract/retail/basePrices?nodeId=1000";

    private static final String REST_URL_WHOLESALE = "/api/prices/v1/dataextract/wholesale?nodeId=88";

    private static final String REST_URL_MIN_PRICE = "/api/prices/v1/dataextract/minPrice?nodeId=A9";

    private static final String REST_URL_COST_PRICE = "/api/prices/v1/dataextract/costPrice";

    private static final String REST_URL_RETAIL_MERGED_PRICE_DELTA = "/api/prices/v1/dataextract/retail/deltas?nodeId=21&includeStorePrice=false&updatedSince=2017-10-23T00:00:00.000Z";

    private static final String REST_URL_WHOLESALE_DELTA = "/api/prices/v1/dataextract/wholesale/deltas?nodeId=21&includeStorePrice=false&updatedSince=2017-10-23T00:00:00.000Z";

    private static final String REST_URL_MIN_PRICE_DELTA = "/api/prices/v1/dataextract/minPrice/deltas?nodeId=21&updatedSince=2017-10-23T00:00:00.000Z";

    protected static final int HTTP_CODE_INVALID_ARGUMENTS = 400;

    protected static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final String NAME_DUMMY = "";

    private static final OngoingResponse DUMMY_RESPONSE = new OngoingResponse(STARTED, SAS_TEST_URL, SAS_TEST_ZIPPED_URL, CURRENT_TIME, EXPECTED_AT, TRANSACTION_ID);

    private static final ErrorResponse ERROR_RESPONSE = new ErrorResponse(TEST_EXCEPTION_MESSAGE);

    private MockMvc mockMvc;

    @Mock
    protected ParallelDataextractService dataExtractService;

    @Mock
    protected ResponseBuilder responseBuilder;


    private DataExtractStatus dataExtractStatus;

    @Mock
    private PriceRequestBuilder priceRequestBuilder;

    @Mock
    private ParallelPriceQueryHelper parallelPriceQueryHelper;

    @Mock
    private PriceProcessorHelper priceProcessorHelper;

    @Mock
    private PriceTypeValidator priceTypeValidator;

    @InjectMocks
    private ParallelPriceDataExtractController controller;

    private PriceRequest priceRequest;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        dataExtractStatus = new DataExtractStatus( null , null , null , null, null, null);
        priceRequest = new PriceRequest();
    }

    @Test
    @DisplayName("Should Return Response Based On Status For Retail Merged price")
    public void shouldReturnResponseBasedOnStatusForRetailMergedPrice() throws Exception {
        givenPriceRequestAndSuccessInput();
        assertExpectedSuccessResponse();
    }

    @Test
    @DisplayName("Should Return Response Based On Status For Retail Sale price")
    public void shouldReturnResponseBasedOnStatusForRetailSalePrice() throws Exception {
        givenPriceRequestAndSuccessInput();
        assertExpectedSuccessResponseForSalePrice();
    }

    @Test
    @DisplayName("Should Return Response Based On Status For Retail Merged price Delta")
    public void shouldReturnResponseBasedOnStatusForRetailDelta() throws Exception {
        givenPriceDeltaRequestAndSuccessInput();
        assertExpectedSuccessResponseForRetailMergedPriceDeltaRequest();
    }

    @Test
    public void shouldReturnResponseBasedOnStatusForWholesaleDelta() throws Exception {
        givenPriceDeltaRequestAndSuccessInput();

        assertExpectedSuccessResponseForWholesaleDeltaRequest();
    }

    @Test
    public void shouldReturnResponseBasedOnStatusForMinPriceDelta() throws Exception {
        givenPriceDeltaRequestAndSuccessInput();

        assertExpectedSuccessResponseForMinPriceDeltaRequest();
    }

    @Test
    @DisplayName("Should Return 400 For Invalid Node Id For Retail Merged Price")
    public void shouldReturn400ForInvalidNodeIdForRetailMergedPrice() throws Exception {
        setPriceRequestValidity(false);
        assertInvalidArguments(REST_URL_RETAIL_MERGED_PRICE);
    }

    @Test
    @DisplayName("Should Return 400 For Invalid Node Id For Retail Sale Price")
    public void shouldReturn400ForInvalidNodeIdForRetailSalePrice() throws Exception {
        setPriceRequestValidity(false);
        assertInvalidArguments(REST_URL_RETAIL_SALE_PRICE);
    }

    @Test
    public void shouldReturn400ForInvalidNodeIdForWholesale() throws Exception {
        setPriceRequestValidity(false);
        assertInvalidArguments(REST_URL_WHOLESALE);
    }

    @Test
    public void shouldReturn400ForInvalidNodeIdForMinPrice() throws Exception {
        setPriceRequestValidity(false);
        assertInvalidArguments(REST_URL_MIN_PRICE);
    }

    @Test
    @DisplayName("Should Return 400 For Invalid Node Id For Retail Merged Price Delta")
    public void shouldReturn400ForInvalidNodeIdForRetailDelta() throws Exception {
        setPriceRequestDeltaValidity(false);
        assertInvalidArguments(REST_URL_RETAIL_MERGED_PRICE_DELTA);
    }

    @Test
    public void shouldReturn400ForInvalidNodeIdForWholesaleDelta() throws Exception {
        setPriceRequestDeltaValidity(false);
        assertInvalidArguments(REST_URL_WHOLESALE_DELTA);
    }

    @Test
    public void shouldReturn400ForInvalidNodeIdForMinPriceDelta() throws Exception {
        setPriceRequestDeltaValidity(false);
        assertInvalidArguments(REST_URL_MIN_PRICE_DELTA);
    }

    @Test
    public void shouldReturnErrorMessageForException() throws Exception {
        givenErrorScenario();

        assertErrorResponse();
    }

    @Test
    @DisplayName("Should Return Error Message For Exception for Retail Sale Price")
    public void shouldReturnErrorMessageForExceptionForRetailSalePrice() throws Exception {
        givenErrorScenario();
        assertErrorResponseForRetailSalePrice();
    }

    @Test
    @DisplayName("Should Return Response Based On Status For Cost Price")
    public void shouldReturnResponseBasedOnStatusForCostPrice() throws Exception {
        givenPriceRequestAndSuccessInput();

        assertExpectedSuccessResponseforCostPriceRequest();
    }

    @Test
    public void shouldReturnErrorMessageForExceptionForCostPrice() throws Exception {
        givenErrorScenario();

        assertErrorResponseForCostPrice();
    }


    private void givenPriceRequestAndSuccessInput() {
        buildPriceRequest();
        setPriceRequestValidity(true);
        when(dataExtractService.extractData(any(PriceRequest.class))).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus, NAME_DUMMY)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);
    }

    private void givenPriceDeltaRequestAndSuccessInput() {
        buildPriceRequest();
        setPriceRequestValidity(true);
        when(dataExtractService.extractData(any(PriceRequest.class))).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus, NAME_DUMMY)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);
    }

    private void assertExpectedSuccessResponse() throws Exception {
        mockMvc.perform(get(REST_URL_RETAIL_MERGED_PRICE)).andExpect(status().is(ANY_STATUS_CODE.value())).andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    private void assertExpectedSuccessResponseForSalePrice() throws Exception {
        mockMvc.perform(get(REST_URL_RETAIL_SALE_PRICE)).andExpect(status().is(ANY_STATUS_CODE.value())).andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    private void assertExpectedSuccessResponseForRetailMergedPriceDeltaRequest() throws Exception {
        mockMvc.perform(get(REST_URL_RETAIL_MERGED_PRICE_DELTA)).andExpect(status().is(ANY_STATUS_CODE.value())).andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    private void assertExpectedSuccessResponseForWholesaleDeltaRequest() throws Exception {
        mockMvc
                .perform(get(REST_URL_WHOLESALE_DELTA))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    private void assertExpectedSuccessResponseForMinPriceDeltaRequest() throws Exception {
        mockMvc
                .perform(get(REST_URL_MIN_PRICE_DELTA))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    private void assertExpectedSuccessResponseforCostPriceRequest() throws Exception {
        mockMvc
                .perform(get(REST_URL_COST_PRICE))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    private void givenErrorScenario() {
        Throwable throwable = new NullPointerException(TEST_EXCEPTION_MESSAGE);
        when(priceTypeValidator.isValidPriceRequest(any(PriceRequest.class))).thenReturn(true);
        when(dataExtractService.extractData(any(PriceRequest.class))).thenThrow(throwable);
        when(responseBuilder.createErrorResponse(anyString())).thenReturn(ERROR_RESPONSE);
    }

    private void assertErrorResponse() throws Exception {
        mockMvc.perform(get(REST_URL_RETAIL_MERGED_PRICE).accept(MediaType.APPLICATION_JSON)).andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR)).andExpect(content().json(asJson(ERROR_RESPONSE)));
        ArgumentCaptor<String> argument = ArgumentCaptor.forClass(String.class);
        verify(responseBuilder).createErrorResponse(argument.capture());
        String message = argument.getValue();
        assertThat(message, startsWith(ERROR_MESSAGE_HEAD));
    }

    private void assertErrorResponseForRetailSalePrice() throws Exception {
        mockMvc.perform(get(REST_URL_RETAIL_SALE_PRICE).accept(MediaType.APPLICATION_JSON)).andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR)).andExpect(content().json(asJson(ERROR_RESPONSE)));
        ArgumentCaptor<String> argument = ArgumentCaptor.forClass(String.class);
        verify(responseBuilder).createErrorResponse(argument.capture());
        String message = argument.getValue();
        assertThat(message, startsWith(ERROR_MESSAGE_HEAD));
    }

    private void assertErrorResponseForCostPrice() throws Exception {
        mockMvc
                .perform(get(REST_URL_COST_PRICE).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR))
                .andExpect(content().json(asJson(ERROR_RESPONSE)));

        ArgumentCaptor<String> argument = ArgumentCaptor.forClass(String.class);
        verify(responseBuilder).createErrorResponse(argument.capture());
        String message = argument.getValue();
        assertThat(message, startsWith(ERROR_MESSAGE_HEAD));
    }

    private void assertInvalidArguments(final String url) throws Exception {
        mockMvc
                .perform(get(url))
                .andExpect(status().is(HTTP_CODE_INVALID_ARGUMENTS));
    }

    private String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }

    private void setPriceRequestValidity(final boolean isValid) {
        buildPriceRequest();
        when(priceTypeValidator.isValidPriceRequest(any(PriceRequest.class))).thenReturn(isValid);
    }

    private void setPriceRequestDeltaValidity(final boolean isValid) {
        buildPriceRequest();
        when(priceTypeValidator.isValidPriceRequest(any(PriceRequest.class))).thenReturn(isValid);
    }

    private void buildPriceRequest() {
        when(priceRequestBuilder.group(any())).thenReturn(priceRequestBuilder);
        when(priceRequestBuilder.queryType(anyString())).thenReturn(priceRequestBuilder);
        when(priceRequestBuilder.priceType(any())).thenReturn(priceRequestBuilder);
        when(priceRequestBuilder.nodeId(anyString())).thenReturn(priceRequestBuilder);
        when(priceRequestBuilder.url(anyString())).thenReturn(priceRequestBuilder);
        when(priceRequestBuilder.isStorePrice(false)).thenReturn(priceRequestBuilder);
        when(priceRequestBuilder.updatedSince(any())).thenReturn(priceRequestBuilder);

        when(priceRequestBuilder.build()).thenReturn(priceRequest);
    }

}
