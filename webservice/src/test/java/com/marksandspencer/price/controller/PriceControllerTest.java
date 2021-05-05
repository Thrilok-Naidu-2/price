package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.marksandspencer.price.configuration.Constant.LAST_RETAIL_PRICE_NOT_FOUND;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class PriceControllerTest {

    private static final String PRICE_PATH = "/api/prices/v1/";

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private static final String NODEID = "21";

    private final List<String> productsIds = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String NO_PRICE_WITH_PRICE_1234_FOUND = "No price with price ID" + PRODUCT_ID + "found.";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PARAMETER_START_DATE = "startDate";

    private static final String PARAMETER_END_DATE = "endDate";

    private static final String PARAMETER_DATE = "date";

    private static final String PARAMETER_LAST_RETAIL_PRICE = "lastRetailPrice";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICE_LIST_BY_VALIDFROMDATE_200_JSON = "contract/raml/responses/get-price-listing-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON = "contract/raml/responses/get-price-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON = "contract/raml/responses/get-prices-productIds-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_LAST_RETAIL_PRICE_JSON = "contract/raml/responses/get-last-retail-price-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_CURRENT_PRICE_JSON = "contract/raml/responses/get-current-price-200.schema.json";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_MINPRICE_200_JSON = "contract/raml/responses/get-minprice-200.schema.json";

    private static final String CONTRACT_RAML_TARGET_PRICERECORD_JSON = "contract/raml/responses/get-price-listing-by-lastupdated-date.schema.json";

    private static final String CONTRACT_RAML_TARGET_PRICE_BY_START_DATE_JSON = "contract/raml/responses/pricelist-by-startdate.schema.json";


    private static final Price PRICE = PriceMapper.mapPrice(PriceFactory.getPrice());

    private static final Price PRICE_LAST_RETAIL_PRICE_1 = PriceMapper.mapLastRetailPrice(PriceFactory.getPrice(), "10.00");

    private static final Price PRICE_LAST_RETAIL_PRICE_2 = PriceMapper.mapLastRetailPrice(PriceFactory.getPrice(PRODUCT_ID_2), "20.00");

    private static final Price PRICE_LAST_RETAIL_PRICE_MULTIPLE_CURRENCY_1 = PriceMapper.mapLastRetailPrice(PriceFactory.getBasicPriceWithMultipleCurrencies(), "10.00");

    private static final Price PRICE_LAST_RETAIL_PRICE_MULTIPLE_CURRENCY_2 = PriceMapper.mapLastRetailPrice(PriceFactory.getBasicPriceWithMultipleCurrencies(PRODUCT_ID_2), LAST_RETAIL_PRICE_NOT_FOUND);

    private static final Price PRICE_LAST_RETAIL_PRICE_MULTIPLE_UOMS_1 = PriceMapper.mapLastRetailPrice(PriceFactory.getBasicPriceWithMultipleUnitOfPrices(PRODUCT_ID_2), "10.00");

    private static final Price PRICE_LAST_RETAIL_PRICE_MULTIPLE_UOMS_2 = PriceMapper.mapLastRetailPrice(PriceFactory.getBasicPriceWithMultipleUnitOfPrices(PRODUCT_ID_2), LAST_RETAIL_PRICE_NOT_FOUND);

    private static final PageImpl<PriceListingByStartDate> priceList = PriceFactory.getPriceListByValidFromDate();

    private static final Price PRICE_WITH_SAPSITECODE = PriceMapper.mapPrice(PriceFactory.getStorePrice());

    private static final Price PRICE_2 = PriceMapper.mapPrice(PriceFactory.getPrice(PRODUCT_ID_2));

    private static final LocalDate START_DATE = PRICE.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom();

    private static final String START_DATE_INVALID_FORMAT = "12-22-11";

    private static final LocalDate END_DATE = PRICE.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidTo();

    private static final String END_DATE_INVALID_FORMAT = "89-090-1";

    private static final String POST_PRODUCT_IDS = "{ \"productIds\": [\"" + PRODUCT_ID + "\", \"" + PRODUCT_ID_2 + "\"]}";

    private static final String RETAIL_PRICE_PATH = "/api/prices/v1/retailPrice/123400/PRICELIST/05";

    private static final String RETAIL_PRICE_PATH_INVALID_NODE_ID = "/api/prices/v1/retailPrice/123400/PRICELIST/12345";

    private static final String RETAIL_PRICE_PATH_MIN_PRICE_NODE_ID = "/api/prices/v1/retailPrice/123400/PRICELIST/01";

    private static final String RETAIL_PRICES_PATH = "/api/prices/v1/retailPrice/PRICELIST/05";

    private static final String RETAIL_PRICES_PATH_MIN_PRICE_NODE_ID = "/api/prices/v1/retailPrice/PRICELIST/01";

    private static final String RETAIL_PRICES_PATH_INVALID_NODE_ID = "/api/prices/v1/retailPrice/PRICELIST/12345";

    private static final String STORE_PRICE_PATH = "/api/prices/v1/retailPrice/123400/STORE/05";

    private static final String STORE_PRICE_PATH_INVALID_NODE_ID = "/api/prices/v1/retailPrice/123400/STORE/12345";

    private static final String STORE_PRICES_PATH = "/api/prices/v1/retailPrice/STORE/05";

    private static final String STORE_PRICES_PATH_INVALID_NODE_ID = "/api/prices/v1/retailPrice/STORE/12345";

    private static final String ORGANISATION_PRICE_PATH = "/api/prices/v1/retailPrice/123400/ORGANISATION/1000";

    private static final String ORGANISATION_PRICES_PATH = "/api/prices/v1/retailPrice/ORGANISATION/1000";

    private static final String RETAIL_MINPRICE_PATH = "/api/prices/v1/minPrice/123400/PRICELIST/01";

    private static final String PATH_PARAM_PRODUCT_ID = "productId";

    private static final String PATH_PARAM_LEVEL = "level";

    private static final String PATH_PARAM_NODE_ID = "nodeId";

    private static final String PATH_PRICE_DETAILS = "/api/prices/v1/retailPrice/{" + PATH_PARAM_PRODUCT_ID + "}/{" + PATH_PARAM_LEVEL + "}/{" + PATH_PARAM_NODE_ID + "}";

    private static final String PATH_RETAIL_PRICE_PRODUCTIDS_POST = "/api/prices/v1/retailPrice/ORGANISATION/1000";

    private static final String PATH_CURRENT_RETAIL_PRICE_PRODUCTIDS_POST = "/api/prices/v1/currentRetailPrice/ORGANISATION/05";

    private final PriceService priceService = mock(PriceServiceImpl.class);

    private static final String OUTLET_NODE_ID = "05";

    private static final String ORGANISATION_NODE_ID = "1000";

    private static final String CURRENT_PRICE_PATH = "/api/prices/v1/currentRetailPrice/" + PRODUCT_ID + "/" + OUTLET_NODE_ID;

    private static final String INVALID_NODE_ID = "12345";

    private static final String CURRENT_PRICE_PATH_INVALID_NODE_ID = "/api/prices/v1/currentRetailPrice/" + PRODUCT_ID + "/" + INVALID_NODE_ID;

    private static final String MINPRICE_NODE_ID = "01";

    private static final LocalDate VALIDFROMDATE = LocalDate.parse("2018-08-07");

    private static final LocalDate VALIDTODATE = LocalDate.parse("2018-08-15");

    private static final String PRICE_LIST_PATH = "/api/prices/v1/priceListByStartDate/PRICELIST/21?startDate=" + VALIDFROMDATE + "&endDate=" + VALIDTODATE + "&page=0&size=2";

    private static final String LASTUPDATEDSTARTDATE = "2017-08-07";

    private static final String LASTUPDATEDTODATE = "2017-11-10";

    private static final String PRICE_LIST_PATH_BY_LASTUPDATED_DATE = "/api/prices/v1/priceListByLastUpdatedDate?updatedFromDate=" + LASTUPDATEDSTARTDATE + "&updatedToDate=" + LASTUPDATEDTODATE + "&page=0&size=2";

    private static final String FUTURE_PRICE_BY_START_DATE_PATH = "/api/prices/v1/futurePriceByStartDate/PRICELIST/21?startDate=" + VALIDFROMDATE + "&endDate=" + VALIDTODATE + "&page=0&size=2";

    private static final String LAST_RETAIL_PRICE = "10.00";

    PageImpl<Price> priceListByLastUpdatedDate = PriceFactory.getMappedPriceListByLastUpdatedDate();

    PageImpl<PriceListingByStartDate> futurePriceByStartDate = PriceFactory.getFuturePriceByStartDate();


    PriceController priceController = new PriceController(priceService);

    @BeforeEach
    public void setup() {
        priceController.setPostArticleRequestLimit(200);
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(priceController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
        when(priceService.isValidNodeId(anyString(), any(PriceEnums.Level.class), anyString())).thenReturn(true);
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

        verify(priceService, never())
                .getPrice(anyString(), any(PriceEnums.Level.class), anyString(), any(LocalDate.class), any(LocalDate.class));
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

        verify(priceService, never())
                .getPrice(anyString(), any(PriceEnums.Level.class), anyString(), any(LocalDate.class), any(LocalDate.class));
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

        verify(priceService, never())
                .getPrice(anyString(), any(PriceEnums.Level.class), anyString(), any(LocalDate.class), any(LocalDate.class));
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
    public void shouldGetLastRetailPricesByProductIdsAndPriceHierarchy() {
        when(priceService.getPricesByLastRetailPrice(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null)).thenReturn(Arrays.asList(PRICE_LAST_RETAIL_PRICE_1, PRICE_LAST_RETAIL_PRICE_2));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_LAST_RETAIL_PRICE, true)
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

        verify(priceService, never())
                .getPrice(anyString(), any(PriceEnums.Level.class), anyString(), any(LocalDate.class), any(LocalDate.class));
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
    public void shouldGetStorePriceWithSapSiteCode() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, null, null)).thenReturn(PRICE_WITH_SAPSITECODE);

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
    public void shouldGetStorePricesWithSapSiteCode() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, null, null)).thenReturn(PRICE_WITH_SAPSITECODE);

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
    public void shouldGetCurrentPrice() {
        LocalDate today = LocalDate.now().minus(1, ChronoUnit.MONTHS);

        when(priceService.getCurrentPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getPrice(), today));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_DATE, today.toString())
                .contentType(ContentType.JSON)
                .when()
                .get(CURRENT_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_CURRENT_PRICE_JSON));
    }

    @Test
    public void shouldGetLastRetailPrice() {
        LocalDate today = LocalDate.now().minus(1, ChronoUnit.MONTHS);

        when(priceService.getLastRetailPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, today)).thenReturn(PriceMapper.mapToLastRetailPrice(PriceFactory.getPrice(), LAST_RETAIL_PRICE_NOT_FOUND, today));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_DATE, today.toString())
                .queryParam(PARAMETER_LAST_RETAIL_PRICE, true)
                .contentType(ContentType.JSON)
                .when()
                .get(CURRENT_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_LAST_RETAIL_PRICE_JSON));
    }

    @Test
    public void shouldGetOrganisationPricesByProductIdAndPriceHierarchyAndStartDateAndEndDate() {
        LocalDate startDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        LocalDate endDate = LocalDate.now().minus(1, ChronoUnit.MONTHS);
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

        verify(priceService, never())
                .getPrice(anyString(), any(PriceEnums.Level.class), anyString(), any(LocalDate.class), any(LocalDate.class));
    }


    @Test
    public void shouldGetMinPriceByProductIdAndStartDateAndEndDateAndPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, MINPRICE_NODE_ID, null, null)).thenReturn(PRICE);
        when(priceService.isValidNodeId(MINPRICE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.MIN_PRICE)).thenReturn(true);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(RETAIL_MINPRICE_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_MINPRICE_200_JSON));
    }


    @Test
    public void shouldNotGetRetailPriceByProductIdAndEndDateAndPriceHierarchy() {
        when(priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null)).thenReturn(PRICE);
        when(priceService.isValidNodeId(OUTLET_NODE_ID, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE)).thenReturn(false);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(RETAIL_PRICE_PATH)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForRetailPriceInvalidNodeId() {
        when(priceService.isValidNodeId(INVALID_NODE_ID, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE)).thenReturn(false);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(RETAIL_PRICE_PATH_INVALID_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForRetailPriceMinPriceNodeId() {
        when(priceService.isValidNodeId(MINPRICE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE)).thenReturn(false);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(RETAIL_PRICE_PATH_MIN_PRICE_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForRetailPricesInvalidNodeId() {
        when(priceService.isValidNodeId(INVALID_NODE_ID, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE)).thenReturn(false);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, END_DATE.toString())
                .queryParam(PARAMETER_END_DATE, START_DATE.toString())
                .contentType(ContentType.JSON).body(POST_PRODUCT_IDS)
                .when()
                .post(RETAIL_PRICES_PATH_INVALID_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForRetailPricesMinPriceNodeId() {
        when(priceService.isValidNodeId(MINPRICE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE)).thenReturn(false);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, END_DATE.toString())
                .queryParam(PARAMETER_END_DATE, START_DATE.toString())
                .contentType(ContentType.JSON).body(POST_PRODUCT_IDS)
                .when()
                .post(RETAIL_PRICES_PATH_MIN_PRICE_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForStorePriceInvalidNodeId() {
        when(priceService.isValidNodeId(INVALID_NODE_ID, PriceEnums.Level.STORE, Constant.RETAIL_PRICE)).thenReturn(false);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(STORE_PRICE_PATH_INVALID_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForStorePricesInvalidNodeId() {
        when(priceService.isValidNodeId(INVALID_NODE_ID, PriceEnums.Level.STORE, Constant.RETAIL_PRICE)).thenReturn(false);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, END_DATE.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .when()
                .post(STORE_PRICES_PATH_INVALID_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGet400ForCurrentPriceInvalidNodeId() {
        when(priceService.isValidNodeId(INVALID_NODE_ID, PriceEnums.Level.STORE, Constant.RETAIL_PRICE)).thenReturn(false);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(CURRENT_PRICE_PATH_INVALID_NODE_ID)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGetPriceListingByValidFromDate() {
        PageRequest pageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);

        when(priceService.isValidStartDateRange(VALIDFROMDATE, VALIDTODATE)).thenReturn(true);
        when(priceService.getPricesByStartDate(PriceEnums.Level.PRICELIST, NODEID, VALIDFROMDATE, VALIDTODATE, pageRequest)).thenReturn(priceList);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(PRICE_LIST_PATH)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICE_LIST_BY_VALIDFROMDATE_200_JSON));
    }

    @Test
    public void shouldGet400ForInvalidDateRangeForPriceListingByValidFromDate() {
        PageRequest pageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE, null);

        when(priceService.isValidStartDateRange(VALIDFROMDATE, VALIDTODATE)).thenReturn(false);
        when(priceService.getPricesByStartDate(PriceEnums.Level.PRICELIST, NODEID, VALIDFROMDATE, VALIDTODATE, pageRequest)).thenReturn(priceList);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(PRICE_LIST_PATH)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    // junit for endpoint - price listing by lastupdated date

    @Test
    public void shouldGetPriceListingByLastUpdatedDate() {

        //PageRequest pageRequest = new PageRequest(PAGE_NO, PAGE_SIZE, null);
        PageRequest pageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);
        when(priceService.getPriceListingByLastUpdatedDate(LASTUPDATEDSTARTDATE, LASTUPDATEDTODATE, pageRequest)).thenReturn(priceListByLastUpdatedDate);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(PRICE_LIST_PATH_BY_LASTUPDATED_DATE)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_TARGET_PRICERECORD_JSON));

    }

    // junit for endpoint - future price

    @Test
    public void shouldGetFuturePrice() {

        //PageRequest pageRequest = new PageRequest(PAGE_NO, PAGE_SIZE, null);
        PageRequest pageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);
        when(priceService.getFuturePriceByStartDate(PriceEnums.AssortmentListType.B, PriceEnums.Level.PRICELIST,NODEID,START_DATE,END_DATE, pageRequest)).thenReturn(futurePriceByStartDate);
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(FUTURE_PRICE_BY_START_DATE_PATH)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_TARGET_PRICERECORD_JSON));

    }

    @Test
    public void shouldGet400WhenArticlesExceedLimitForPostRetailPrice() {


        given()

                .body(returnProductIdsMoreThanLimit(priceController.getPostArticleRequestLimit()))
                .contentType(ContentType.JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .post(PATH_RETAIL_PRICE_PRODUCTIDS_POST)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }


    @Test
    public void shouldGet400WhenArticlesExceedLimitForPostCurrentRetailPrice() {

        given()
                .body(returnProductIdsMoreThanLimit(priceController.getPostArticleRequestLimit()))
                .contentType(ContentType.JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .post(PATH_CURRENT_RETAIL_PRICE_PRODUCTIDS_POST)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    private ProductIds returnProductIdsMoreThanLimit(int limit) {

        List<String> productIds = new ArrayList<>(limit + 1);

        for (int i = 0; i < limit + 1; i++) {
            productIds.add(Integer.toString(i));
        }

        ProductIds ids = new ProductIds();
        ids.setProductIds(productIds);
        return ids;
    }

}