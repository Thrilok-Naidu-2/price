package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import com.marksandspencer.price.service.impl.WholesalePriceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WholeSalePriceControllerTest {

    private static final String PRODUCT_ID = "123400";

    private static final String PARAMETER_START_DATE = "startDate";

    private static final String PARAMETER_END_DATE = "endDate";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON = "contract/raml/responses/get-price-200.schema.json";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final Price WHOLESALEPRICE = PriceMapper.mapPrice(PriceFactory.getWholesalePrice());

    private static final LocalDate START_DATE = WHOLESALEPRICE.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom();

    private static final LocalDate END_DATE = WHOLESALEPRICE.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidTo();

    private static final String WHOLESALE_PRICE_PATH = "/api/prices/v1/wholesalePrice/123400/PRICELIST/05";

    private static final String WHOLESALE_PRICE_PATH_INVALID_NODE_ID = "/api/prices/v1/wholesalePrice/123400/PRICELIST/12345";

    private final WholesalePriceService wholesalePriceService = mock(WholesalePriceImpl.class);

    private final PriceService priceService = mock(PriceServiceImpl.class);

    private static final String OUTLET_NODE_ID = "05";

    private static final String INVALID_NODE_ID = "12345";

    private static final String PRODUCT_ID_2 = "5678";

    private final List<String> PRODUCT_IDS = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final Price WHOLESALEPRICE_2 = PriceMapper.mapPrice(PriceFactory.getWholesalePrice(PRODUCT_ID_2));

    private static final String POST_PRODUCT_IDS = "{ \"productIds\": [\"" + PRODUCT_ID + "\", \"" + PRODUCT_ID_2 + "\"]}";

    private static final String WHOLESALE_PRICES_PATH = "/api/prices/v1/wholesalePrice/PRICELIST/05";

    private static final String WHOLESALE_PRICES_PATH_INVALID_NODE_ID = "/api/prices/v1/wholesalePrice/PRICELIST/12345";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON = "contract/raml/responses/get-prices-productIds-200.schema.json";

    WholesalePriceController wholesalePriceController = new WholesalePriceController(wholesalePriceService, priceService);

    @BeforeEach
    public void setup() {
        wholesalePriceController.setPostArticleRequestLimit(200);
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(wholesalePriceController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
        when(priceService.isValidNodeId(anyString(), any(PriceEnums.Level.class), anyString())).thenReturn(true);
    }

    @Test
    public void shouldGetWholesalePriceByProductIdAndPriceHierarchy() {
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
    public void shouldGetWholesalePriceByProductIdAndStartdateAndEnddatePriceHierarchy() {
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
    public void shouldGetWholesalePriceByProductIdAndStartDateAndPriceHierarchy() {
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
    public void shouldGetWholesalePriceByProductIdAndEndDateAndPriceHierarchy() {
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

    @Test
    public void shouldGet400ForWholeSaleInvalidNodeId() {
        when(priceService.isValidNodeId(INVALID_NODE_ID, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE)).thenReturn(false);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(WHOLESALE_PRICE_PATH_INVALID_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGetWholesalePricesByProductIdsAndPriceHierarchy() {
        when(wholesalePriceService.getWholesalePrices(PRODUCT_IDS, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null)).thenReturn(Arrays.asList(WHOLESALEPRICE, WHOLESALEPRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(WHOLESALE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetWholesalePricesByProductIdsAndStartDateAndEndDatePriceHierarchy() {
        when(wholesalePriceService.getWholesalePrices(PRODUCT_IDS, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, LocalDate.now())).thenReturn(Arrays.asList(WHOLESALEPRICE, WHOLESALEPRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(WHOLESALE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetWholesalePricesByProductIdsAndStartDateAndPriceHierarchy() {
        when(wholesalePriceService.getWholesalePrices(PRODUCT_IDS, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null)).thenReturn(Arrays.asList(WHOLESALEPRICE, WHOLESALEPRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(WHOLESALE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetWholesalePricesByProductIdsAndEndDateAndPriceHierarchy() {
        when(wholesalePriceService.getWholesalePrices(PRODUCT_IDS, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, LocalDate.now())).thenReturn(Arrays.asList(WHOLESALEPRICE, WHOLESALEPRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(WHOLESALE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGet400ForStartDateLaterThanEndDateForGetPrices() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, END_DATE.toString())
                .queryParam(PARAMETER_END_DATE, START_DATE.toString())
                .contentType(ContentType.JSON).body(POST_PRODUCT_IDS)
                .when()
                .post(WHOLESALE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

    }

    @Test
    public void shouldGet400ForRetailPricesInvalidNodeId() {
        when(priceService.isValidNodeId(INVALID_NODE_ID, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE)).thenReturn(false);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, END_DATE.toString())
                .queryParam(PARAMETER_END_DATE, START_DATE.toString())
                .contentType(ContentType.JSON).body(POST_PRODUCT_IDS)
                .when()
                .post(WHOLESALE_PRICES_PATH_INVALID_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

}
