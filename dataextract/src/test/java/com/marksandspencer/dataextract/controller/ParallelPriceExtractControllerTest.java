package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@RunWith(MockitoJUnitRunner.class)
public class ParallelPriceExtractControllerTest  {

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String SAS_TEST_ZIPPED_URL = "https://sastestzippedurl";

    private static final HttpStatus ANY_STATUS_CODE = HttpStatus.ACCEPTED;

    private static final String REST_URL = "/api/prices/v1/dataextract/pricelist?priceListId=1000";

    protected static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final OngoingResponse DUMMY_RESPONSE = new OngoingResponse(STARTED, SAS_TEST_URL, SAS_TEST_ZIPPED_URL, CURRENT_TIME, EXPECTED_AT);

    private static final ErrorResponse ERROR_RESPONSE = new ErrorResponse(TEST_EXCEPTION_MESSAGE);

    private MockMvc mockMvc;

    @Mock
    protected ParallelDataextractService dataExtractService;

    @Mock
    protected ResponseBuilder responseBuilder;


    private DataExtractStatus dataExtractStatus;

    @Mock
    private ParallelPriceQueryHelper parallelPriceQueryHelper;

    @InjectMocks
    private ParallelPriceListController controller;

    private PriceRequest priceRequest;

    @Before
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        dataExtractStatus = new DataExtractStatus( null , null , null , null);
        priceRequest = new PriceRequest();
    }

    @Test
    public void shouldReturnResponseBasedOnStatus() throws Exception {
        givenPriceRequestAndSuccessInput();

        assertExpectedSuccessResponse();
    }

    @Test
    public void shouldReturnErrorMessageForException() throws Exception {
        givenErrorScenario();

        assertErrorResponse();
    }

    private void givenPriceRequestAndSuccessInput() {
        when(dataExtractService.extractData(any(PriceRequest.class))).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);
    }

    private void assertExpectedSuccessResponse() throws Exception {
        mockMvc
                .perform(get(REST_URL))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    private void givenErrorScenario() {
        Throwable throwable = new NullPointerException(TEST_EXCEPTION_MESSAGE);
        when(dataExtractService.extractData(any(PriceRequest.class))).thenThrow(throwable);
        when(responseBuilder.createErrorResponse(anyString())).thenReturn(ERROR_RESPONSE);
    }

    private void assertErrorResponse() throws Exception {
        mockMvc
                .perform(get(REST_URL))
                .andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR))
                .andExpect(content().json(asJson(ERROR_RESPONSE)));

        ArgumentCaptor<String> argument = ArgumentCaptor.forClass(String.class);
        verify(responseBuilder).createErrorResponse(argument.capture());
        String message = argument.getValue();
        assertThat(message, startsWith(AbstractExtractController.ERROR_MESSAGE_HEAD));
    }

    private String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }

}
