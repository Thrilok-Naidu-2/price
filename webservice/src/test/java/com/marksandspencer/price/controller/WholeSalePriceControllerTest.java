package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.mapper.WholeSalePriceMapper;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.price.service.impl.WholesalePriceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WholeSalePriceControllerTest {

    private static final String PRODUCT_ID = "123400";

    private static final String PARAMETER_START_DATE = "startDate";

    private static final String PARAMETER_END_DATE = "endDate";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON = "contract/raml/responses/get-price-200.schema.json";

    private static final Price WHOLESALEPRICE = WholeSalePriceMapper.mapPrice(PriceFactory.getWholesalePrice());

    private static final LocalDate START_DATE = WHOLESALEPRICE.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom();

    private static final String WHOLESALE_PRICE_PATH = "/api/prices/v1/wholesalePrice/123400/PRICELIST/05";

    private final WholesalePriceService wholesalePriceService = mock(WholesalePriceImpl.class);

    private static final String OUTLET_NODE_ID = "05";


    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new WholesalePriceController(wholesalePriceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndPriceHierarchy() {
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null)).thenReturn(WHOLESALEPRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(WHOLESALE_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndStartdateAndEnddatePriceHierarchy() {
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, LocalDate.now())).thenReturn(WHOLESALEPRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
                .when()
                .get(WHOLESALE_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndStartDateAndPriceHierarchy() {
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null)).thenReturn(WHOLESALEPRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .when()
                .get(WHOLESALE_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndEndDateAndPriceHierarchy() {
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, LocalDate.now())).thenReturn(WHOLESALEPRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
                .when()
                .get(WHOLESALE_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

}
