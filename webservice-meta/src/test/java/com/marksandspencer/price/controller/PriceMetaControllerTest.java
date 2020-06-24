package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.response.PriceCountResponse;
import com.marksandspencer.price.handler.exception.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.service.PriceMetaService;
import com.marksandspencer.price.service.impl.PriceServiceMetaImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Price Meta Controller Test")
public class PriceMetaControllerTest {

    private static final String PRICE_META_PATH = "/api/meta/v1/";

    private static final String COUNT_PATH = PRICE_META_PATH + "iDoc/count";

    private static final String INTERFACE_TYPE = "I0035";

    private PriceMetaService priceMetaService = mock(PriceServiceMetaImpl.class);

    private StandaloneMockMvcBuilder mockMvcBuilder;

    @BeforeEach
    public void setup() {
        priceMetaService = mock(PriceServiceMetaImpl.class);
        mockMvcBuilder = MockMvcBuilders.standaloneSetup(new PriceMetaController(priceMetaService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
    }

    @Test
    @DisplayName("Should Get 200 Price By Id For Json")
    public void shouldGet200PriceByIdForJson() {
        when(priceMetaService.getPriceCount(INTERFACE_TYPE)).thenReturn(new PriceCountResponse(100L));
        given().when().get(COUNT_PATH + "?interfaceType=" + INTERFACE_TYPE).then().statusCode(SC_OK).body("count", equalTo(100));
        verify(priceMetaService, times(1)).getPriceCount(INTERFACE_TYPE);
    }
}
