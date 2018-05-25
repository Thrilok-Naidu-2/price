package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.price.service.impl.WholesalePriceImpl;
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

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class WholeSalePriceControllerTest {

    private static final String PRICE_PATH = "/api/prices/v1/";

    private static final String PRICE_LISTING_PATH = PRICE_PATH + "listing?page=0&size=2";

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private final List<String> productsIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String NO_PRICE_WITH_PRICE_1234_FOUND = "No price with price ID" + PRODUCT_ID +  "found.";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PARAMETER_START_DATE = "startDate";

    private static final String PARAMETER_END_DATE = "endDate";

    private static final String PARAMETER_DATE = "date";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICE_200_JSON = "contract/raml/responses/get-price-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRODUCTIDS_200_JSON = "contract/raml/responses/get-prices-productIds-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_CURRENT_PRICE_JSON = "contract/raml/responses/get-current-price-200.schema.json";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_LISTING_200_EXAMPLE_JSON = "contract/raml/responses/get-prices-listing-200.example.json";

    private static final Price PRICE = PriceMapper.mapPrice(PriceFactory.getPrice());

    private static final Price PRICE_2 = PriceMapper.mapPrice(PriceFactory.getPrice(PRODUCT_ID_2));

    private static final LocalDate START_DATE = PRICE.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom();

    private static final String START_DATE_INVALID_FORMAT = "12-22-11";

    private static final LocalDate END_DATE = PRICE.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidTo();

    private static final String END_DATE_INVALID_FORMAT = "89-090-1";

    private static final String POST_PRODUCT_IDS = "{ \"productIds\": [\"" + PRODUCT_ID + "\", \"" + PRODUCT_ID_2 + "\"]}";

    private static final String WHOLESALE_PRICE_PATH = "/api/prices/v1/wholesalePrice/123400/PRICELIST/05";

    private static final String RETAIL_PRICES_PATH = "/api/prices/v1/retailPrice/PRICELIST/05";

    private static final String STORE_PRICE_PATH = "/api/prices/v1/retailPrice/123400/STORE/05";

    private static final String STORE_PRICES_PATH = "/api/prices/v1/retailPrice/STORE/05";

    private static final String ORGANISATION_PRICE_PATH = "/api/prices/v1/retailPrice/123400/ORGANISATION/1000";

    private static final String ORGANISATION_PRICES_PATH = "/api/prices/v1/retailPrice/ORGANISATION/1000";

    private static final String PATH_PARAM_PRODUCT_ID = "productId";

    private static final String PATH_PARAM_LEVEL = "level";

    private static final String PATH_PARAM_NODE_ID = "nodeId";

    private static final String PATH_PRICE_DETAILS = "/api/prices/v1/retailPrice/{" + PATH_PARAM_PRODUCT_ID + "}/{" + PATH_PARAM_LEVEL + "}/{" + PATH_PARAM_NODE_ID + "}";

    private final WholesalePriceService wholesalePriceService = mock(WholesalePriceImpl.class);

    private static final String OUTLET_NODE_ID = "05";

    private static final String ORGANISATION_NODE_ID = "1000";

    private static final String CURRENT_PRICE_PATH = "/api/prices/v1/currentRetailPrice/" + PRODUCT_ID + "/" + OUTLET_NODE_ID;

    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new WholesalePriceController(wholesalePriceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetRetailPriceByProductIdAndPriceHierarchy() {
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null)).thenReturn(PRICE);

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
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, LocalDate.now())).thenReturn(PRICE);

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
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null)).thenReturn(PRICE);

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
        when(wholesalePriceService.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, LocalDate.now())).thenReturn(PRICE);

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
