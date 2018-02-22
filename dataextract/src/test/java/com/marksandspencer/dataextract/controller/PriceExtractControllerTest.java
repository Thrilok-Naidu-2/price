package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.exception.InvalidSalesOrgException;
import com.marksandspencer.dataextract.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class PriceExtractControllerTest {

    private static final String PRODUCT_HIERARCHY_DATAEXTRACT_PATH = "/api/prices/v1/dataextract/pricelist?salesOrg=6000&priceList=21";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";



    protected static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    protected static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    protected static final String SAS_TEST_URL = "https://sastesturl";

    protected static final HttpStatus ANY_STATUS_CODE = HttpStatus.ACCEPTED;

    protected static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    protected static final int HTTP_CODE_NOT_FOUND_ERROR = 404;

    protected static final String TEST_EXCEPTION_MESSAGE = "TestException";

    protected static final OngoingResponse DUMMY_RESPONSE = new OngoingResponse(STARTED, SAS_TEST_URL, CURRENT_TIME, EXPECTED_AT);

    protected static final ErrorResponse ERROR_RESPONSE = new ErrorResponse(TEST_EXCEPTION_MESSAGE);

    @Mock
    protected MockMvc mockMvc;

    @Mock
    protected MockMvcBuilder mockMvcBuilder;

    @Mock
    protected DataExtractService dataExtractService = mock(DataExtractService.class);


    protected ResponseBuilder responseBuilder = mock(ResponseBuilder.class);

    protected DataExtractStatus dataExtractStatus;


    @InjectMocks
    private PriceListExtractController priceListExtractController;

    @Before
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PriceListExtractController(dataExtractService, responseBuilder)).setCustomArgumentResolvers().setControllerAdvice(new RestResponseEntityExceptionHandler()).build();
    }


    protected String getPath() {
        return PRODUCT_HIERARCHY_DATAEXTRACT_PATH;
    }

    @Test
    public void shouldReturnResponseBasedOnStatus() throws Exception {
        when(dataExtractService.extractDataBySalesOrg(anyString(), anyString())).thenReturn(dataExtractStatus);
        when(responseBuilder.createResponse(dataExtractStatus)).thenReturn(DUMMY_RESPONSE);
        when(responseBuilder.selectStatusCode(dataExtractStatus)).thenReturn(ANY_STATUS_CODE);

        mockMvc
                .perform(get(getPath()))
                .andExpect(status().is(ANY_STATUS_CODE.value()))
                .andExpect(content().json(asJson(DUMMY_RESPONSE)));
    }

    @Test
    public void shouldReturnErrorMessageForException() throws Exception {
        Throwable throwable = new NullPointerException("test exception");
        when(dataExtractService.extractDataBySalesOrg("6000", "21")).thenThrow(throwable);

        MvcResult result = mockMvc
                .perform(get(getPath()))
                .andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR))
                .andReturn();
        String body = result.getResponse().getContentAsString();
        System.out.println("body is :" + body);
    }

    @Test
    public void shouldReturnUnsupportedSalesOrgMessageForException() throws Exception {
        Throwable throwable = new InvalidSalesOrgException("6000");
        when(dataExtractService.extractDataBySalesOrg("6000", "21")).thenThrow(throwable);

        MvcResult result = mockMvc
                .perform(get(getPath()))
                .andExpect(status().is(HTTP_CODE_NOT_FOUND_ERROR))
                .andReturn();
        String body = result.getResponse().getContentAsString();
        System.out.println("body is :" + body);
    }

    protected String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }
}
