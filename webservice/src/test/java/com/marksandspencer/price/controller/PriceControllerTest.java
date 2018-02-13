package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.PriceHistoryConfig;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import static com.marksandspencer.price.utility.Constants.ACTUAL_JSON_PRICE;
import static com.marksandspencer.price.utility.Constants.ACTUAL_JSON_PRICES;
import static com.marksandspencer.price.utility.Constants.JSON_PRICE;
import static com.marksandspencer.price.utility.Constants.JSON_PRICES;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PriceControllerTest {

    private static final String PRICE_PATH = "/api/prices/v1/";

    private static final String PRICE_LISTING_PATH = PRICE_PATH + "listing?page=0&size=2";

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    public static final String MONTHS_BACK = "3";

    public static final String YEARS_BACK = "0";

    private final List<String> productsIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String NO_PRICE_WITH_PRICE_1234_FOUND = "No price with price ID" + PRODUCT_ID +  "found.";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PARAMETER_START_DATE = "startDate";

    private static final String PARAMETER_END_DATE = "endDate";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON = "contract/raml/responses/get-price-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON = "contract/raml/responses/get-prices-productIds-200.schema.json";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_LISTING_200_EXAMPLE_JSON = "contract/raml/responses/get-prices-listing-200.example.json";

    private static final Price PRICE = PriceFactory.getPrice();

    private static final Price PRICE_2 = PriceFactory.getPrice(PRODUCT_ID_2);

    private static final LocalDate START_DATE = PRICE.getPriceHierarchies().get(0).getPriceInfoList().get(0).getValidFrom();

    private static final String START_DATE_INVALID_FORMAT = "12-22-11";

    private static final LocalDate END_DATE = PRICE.getPriceHierarchies().get(0).getPriceInfoList().get(0).getValidTo();

    private static final String END_DATE_INVALID_FORMAT = "89-090-1";

    private static final String POST_PRODUCT_IDS = "{ \"productIds\": [\"" + PRODUCT_ID + "\", \"" + PRODUCT_ID_2 + "\"]}";

    private static final String RETAIL_PRICE_PATH = "/api/prices/v1/retailPrice/123400/PRICELIST/05";

    private static final String RETAIL_PRICES_PATH = "/api/prices/v1/retailPrice/PRICELIST/05";

    private static final String STORE_PRICE_PATH = "/api/prices/v1/retailPrice/123400/STORE/05";

    private static final String STORE_PRICES_PATH = "/api/prices/v1/retailPrice/STORE/05";

    private static final String ORGANISATION_PRICE_PATH = "/api/prices/v1/retailPrice/123400/ORGANISATION/1000";

    private static final String ORGANISATION_PRICES_PATH = "/api/prices/v1/retailPrice/ORGANISATION/1000";

    private static final String PATH_PARAM_PRODUCT_ID = "productId";

    private static final String PATH_PARAM_LEVEL = "level";

    private static final String PATH_PARAM_NODE_ID = "nodeId";

    private static final String PATH_PRICE_DETAILS = "/api/prices/v1/retailPrice/{" + PATH_PARAM_PRODUCT_ID + "}/{" + PATH_PARAM_LEVEL + "}/{" + PATH_PARAM_NODE_ID + "}";

    private final PriceService priceService = mock(PriceServiceImpl.class);

    private final PriceHistoryConfig priceHistoryConfig = mock(PriceHistoryConfig.class);

    private static final String OUTLET_NODE_ID = "05";

    private static final String ORGANISATION_NODE_ID = "1000";

    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new PriceController(priceService, priceHistoryConfig)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetPriceListing() throws Exception {
        when(priceService.getPricesListings(any(Pageable.class))).thenReturn(PriceFactory.getPriceList());

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
        .when()
                .get(PRICE_LISTING_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_LISTING_200_EXAMPLE_JSON));

        verify(priceService, times(1)).getPricesListings(any(Pageable.class));
    }

    @Test
    public void shouldGetPriceByProductId() {
        when(priceService.getPrice(PRODUCT_ID)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(PRICE_PATH + PRODUCT_ID)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGet404ForUnavailablePriceByProductId() {
        when(priceService.getPrice(PRODUCT_ID)).thenThrow(new NoPriceFoundException(NO_PRICE_WITH_PRICE_1234_FOUND));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(PRICE_PATH + PRODUCT_ID)
        .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForInvalidDateFormats() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE_INVALID_FORMAT)
                .queryParam(PARAMETER_END_DATE, END_DATE_INVALID_FORMAT)
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

        verify(priceService, never()).getPricesListings(any(Pageable.class));

    }

    @Test
    public void shouldGet400ForInvalidStartDateFormat() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE_INVALID_FORMAT)
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

        verify(priceService, never()).getPricesListings(any(Pageable.class));
    }

    @Test
    public void shouldGet400ForInvalidEndDateFormat() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_END_DATE, END_DATE_INVALID_FORMAT)
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

        verify(priceService, never()).getPricesListings(any(Pageable.class));
    }

    @Test
    public void shouldGet400ForStartDateLaterThanEndDateForGetPrice() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, END_DATE.toString())
                .queryParam(PARAMETER_END_DATE, START_DATE.toString())
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

    }

    @Test
    public void shouldGet400ForStartDateLaterThanEndDateForGetPrices() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, END_DATE.toString())
                .queryParam(PARAMETER_END_DATE, START_DATE.toString())
                .contentType(ContentType.JSON).body(POST_PRODUCT_IDS)
        .when()
                .post(RETAIL_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

    }

    @Test
    public void shouldGetRetailPriceByProductIdAndPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndStartdateAndEnddatePriceHierarchy() {
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, LocalDate.now())).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetRetailPriceHistoryByProductIdAndStartdateAndEnddatePriceHierarchy() {
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPriceHistory(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, LocalDate.now().minusMonths(4))).thenReturn(ACTUAL_JSON_PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, LocalDate.now().minusMonths(4).toString())
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(is(JSON_PRICE));
    }

    @Test
    public void shouldGetRetailPriceHistoriesByProductIdAndStartdateAndEnddatePriceHierarchy() {
        ProductIds prodIds = new ProductIds();
        prodIds.setProductIds(productsIds);
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPriceHistories(prodIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, LocalDate.now().minusMonths(4))).thenReturn(ACTUAL_JSON_PRICES);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, LocalDate.now().minusMonths(4).toString())
                .body(POST_PRODUCT_IDS)
        .when()
                .post(RETAIL_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(is(JSON_PRICES));
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndStartDateAndPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndEndDateAndPriceHierarchy() {
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, LocalDate.now())).thenReturn(PRICE);


        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetRetailPricesByProductIdsAndPriceHierarchy() {
        when(priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null)).thenReturn(Arrays.asList(PRICE, PRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
        .when()
                .post(RETAIL_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetRetailPricesByProductIdsAndStartdateAndEnddatePriceHierarchy() {
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, LocalDate.now())).thenReturn(Arrays.asList(PRICE, PRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
        .when()
                .post(RETAIL_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetRetailPricesByProductIdsAndStartDateAndPriceHierarchy() {
        when(priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null)).thenReturn(Arrays.asList(PRICE, PRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
        .when()
                .post(RETAIL_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetRetailPricesByProductIdsAndEndDateAndPriceHierarchy() {
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, LocalDate.now())).thenReturn(Arrays.asList(PRICE, PRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_END_DATE, LocalDate.now().toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
        .when()
                .post(RETAIL_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGet400ForInvalidStorePriceDateFormat() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, END_DATE.toString())
                .when()
                .get(STORE_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

        verify(priceService, never()).getPricesListings(any(Pageable.class));
    }

    @Test
    public void shouldGetStorePriceByProductIdAndPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, null, null)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(STORE_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetStorePriceByProductIdAndStartDateAndEndDatePriceHierarchy() {
        LocalDate startDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        LocalDate endDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, startDate, endDate)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, startDate.toString())
                .queryParam(PARAMETER_END_DATE, endDate.toString())
                .when()
                .get(STORE_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGetStorePricesByProductIdAndStartDateAndEndDatePriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, null, null)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(STORE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetStorePricesByProductIdAndPriceHierarchy() {
        LocalDate startDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        LocalDate endDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, startDate, endDate)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, startDate.toString())
                .queryParam(PARAMETER_END_DATE, endDate.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(STORE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetOrganisationPriceByProductIdAndPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.ORGANISATION, ORGANISATION_NODE_ID, null, null)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(ORGANISATION_PRICE_PATH)
         .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON));
    }

    @Test
    public void shouldGet404ForUnavailablePriceByPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.ORGANISATION, ORGANISATION_NODE_ID, null, null)).thenThrow(new NoPriceFoundException("Price not found"));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(ORGANISATION_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet404ForUnavailablePriceByPriceHierarchyAndDates() {
        final LocalDate now = LocalDate.now();

        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.ORGANISATION, ORGANISATION_NODE_ID, START_DATE, now)).thenThrow(new NoPriceFoundException("Price not found"));
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, now.toString())
                .contentType(ContentType.JSON)
        .when()
                .get(ORGANISATION_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGetOrganisationPricesByProductIdAndPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.ORGANISATION, ORGANISATION_NODE_ID, null, null)).thenReturn(PRICE);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
        .when()
                .post(ORGANISATION_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGetOrganisationPricesByProductIdAndPriceHierarchyAndStartDateAndEndDate() {
        LocalDate startDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        LocalDate endDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        when(priceHistoryConfig.getMonths()).thenReturn(MONTHS_BACK);
        when(priceHistoryConfig.getYears()).thenReturn(YEARS_BACK);
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.ORGANISATION, ORGANISATION_NODE_ID, startDate, endDate)).thenReturn(null);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, startDate.toString())
                .queryParam(PARAMETER_END_DATE, endDate.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
        .when()
                .post(ORGANISATION_PRICES_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON));
    }

    @Test
    public void shouldGet400ForInvalidStorePricesDateFormat() {
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, END_DATE.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(STORE_PRICES_PATH)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));

        verify(priceService, never()).getPricesListings(any(Pageable.class));
    }
}
